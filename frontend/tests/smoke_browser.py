"""Recette de l'interface Angular compilée dans Chromium, avec serveur REST simulé.

Prérequis optionnels de test : Python, Playwright et Chromium local.
Exécution : npm run build puis python tests/smoke_browser.py.
Le test ne remplace pas les tests d'intégration Spring/MySQL.
"""
from pathlib import Path
from urllib.parse import urlsplit, parse_qs
import json, mimetypes, os, copy
from playwright.sync_api import sync_playwright, expect

FRONTEND = Path(__file__).resolve().parents[1]
DIST = FRONTEND / 'dist/stagepilot/browser'
STATIC = FRONTEND.parent / 'src/main/resources/static'
ORIGIN = 'http://stagepilot:8080'
STAGES = [
    {'id':1,'sujet':'Application de suivi des demandes','etudiant':'Lina Kacem','enseignant':'Amine Mansour','entreprise':'Nova Informatique','dateDebut':'2027-02-01','dateFin':'2027-06-30','statut':'EN_COURS'},
    {'id':2,'sujet':'Catalogue de produits','etudiant':'Youssef Trabelsi','enseignant':'Amine Mansour','entreprise':'Tech Solutions','dateDebut':'2027-02-01','dateFin':'2027-06-30','statut':'PLANIFIE'}
]
def fixture(stage):
    return {'stage':stage,'avancements':[],'livrables':[],
            'etapes':[{'id':1,'libelle':'Cadrage du sujet','statut':'A_VALIDER'},{'id':2,'libelle':'Réalisation','statut':'A_VALIDER'},{'id':3,'libelle':'Finalisation','statut':'A_VALIDER'}],
            'reunions':[{'id':1,'dateReunion':'2027-02-10','sujet':'Réunion de lancement','compteRendu':'Objectifs'}],
            'observations':[{'id':1,'dateObservation':'2026-12-20','contenu':'Le sujet est défini.','recommandation':'Préparer la conception.'}]}

class Backend:
    def __init__(self, role):
        self.role = role
        self.data = {s['id']:fixture(s) for s in copy.deepcopy(STAGES)}
        self.writes = []
        self.logged_out = False
    def handle(self, route):
        req=route.request
        url=urlsplit(req.url)
        path=url.path
        def response(data, status=200):
            route.fulfill(status=status, content_type='application/json', body='' if status==204 else json.dumps(data))
        if path == '/login':
            return route.fulfill(status=200, content_type='text/html',body='<h1>Connexion</h1>')
        if path == '/logout':
            assert req.method=='POST'
            assert '_csrf=fixture-token' in (req.post_data or '')
            self.logged_out=True
            # Le faux serveur retourne ici la vue de connexion sans redirection réseau.
            # La redirection réelle POST /logout est gérée par la configuration Spring.
            return route.fulfill(status=200,content_type='text/html',body='<h1>Connexion</h1>')
        if path == '/api/session':
            return response({'role':self.role,'username':self.role+'1','nom':'Amine Mansour' if self.role=='enseignant' else 'Lina Kacem'}) if self.role else response({},401)
        if path == '/api/csrf':
            return response({'header':'X-CSRF-TOKEN','token':'fixture-token'})
        if path.startswith('/api/'):
            parts=path.split('/')
            assert parts[2]==self.role
            if len(parts)==4:
                return response(STAGES if self.role=='enseignant' else STAGES[:1])
            record=self.data[int(parts[4])]
            if len(parts)==5: return response(record['stage'])
            kind=parts[5]
            if req.method=='GET': return response(record[kind])
            assert req.headers['x-csrf-token']=='fixture-token'
            body=req.post_data_json if req.post_data else {}
            self.writes.append((req.method,kind,body))
            if req.method=='POST':
                item={'id':100+len(self.writes),**body}
                if kind=='avancements': item['dateDeclaration']='2026-12-26'
                if kind=='livrables': item['dateDepot']='2026-12-26'
                if kind=='observations': item['dateObservation']='2026-12-26'
                record[kind].append(item)
                return response(item,201)
            item=next(x for x in record[kind] if x['id']==int(parts[6]))
            if req.method=='DELETE':
                record[kind].remove(item); return response(None,204)
            if kind=='etapes':
                item['statut']=parse_qs(url.query)['statut'][0]
                return response(None,204)
            item.update(body)
            return response(item)
        if path.startswith('/css/') or path.startswith('/js/'):
            f=STATIC/path.lstrip('/')
        elif path.startswith('/csr/'):
            f=DIST/(path.removeprefix('/csr/') or 'index.html')
        else:
            return route.fulfill(status=404,body='Not found')
        if not f.is_file(): return route.fulfill(status=404,body='Not found')
        return route.fulfill(status=200,content_type=mimetypes.guess_type(f)[0] or 'application/octet-stream',body=f.read_bytes())

def open_workspace(browser, role):
    context=browser.new_context(viewport={'width':1440,'height':1000})
    backend=Backend(role)
    page=context.new_page()
    errors=[]
    page.on('pageerror',lambda error:errors.append(str(error)))
    page.route(ORIGIN+'/**',backend.handle)
    page.goto(ORIGIN+'/csr/')
    if role: expect(page.get_by_role('heading',name='Bonjour, '+('Amine' if role=='enseignant' else 'Lina'))).to_be_visible()
    return context,page,backend,errors

def nav(page,name):
    page.get_by_role('navigation').get_by_role('link',name=name,exact=True).click()
    expect(page.get_by_role('heading',name=name,exact=True,level=1)).to_be_visible()

with sync_playwright() as p:
    browser=p.chromium.launch(executable_path=os.environ.get('CHROMIUM_PATH','/usr/bin/chromium'),headless=True,args=['--no-sandbox','--no-proxy-server'])
    ctx,page,backend,errors=open_workspace(browser,'etudiant')
    # Navigation, sidebar et menu compte.
    page.get_by_role('button',name='Afficher ou masquer le menu').click()
    expect(page.locator('#sidebar')).to_be_hidden()
    page.get_by_role('button',name='Afficher ou masquer le menu').click()
    expect(page.locator('#sidebar')).to_be_visible()
    if os.environ.get('SCREENSHOT_DIR'): page.screenshot(path=os.path.join(os.environ['SCREENSHOT_DIR'],'dashboard.png'))
    nav(page,'Mon stage')
    expect(page.get_by_role('button',name='Consulter le suivi détaillé')).to_have_count(1)
    page.get_by_role('button',name='Consulter le suivi détaillé').click()
    dialog=page.get_by_role('dialog')
    expect(dialog).to_be_visible()
    dialog.get_by_role('tab',name='Réunions').click()
    expect(dialog.locator('.calendar-grid')).to_be_visible()
    dialog.get_by_role('button',name='Fermer').click()
    expect(dialog).not_to_be_visible()
    expect(page.get_by_role('heading',name='Mon stage')).to_be_visible()
    nav(page,'Mes avancements')
    page.get_by_role('button',name='Déclarer un avancement').click()
    dialog.get_by_label('Travaux réalisés').fill('Conception UML terminée')
    dialog.get_by_role('button',name='Enregistrer').click()
    expect(page.get_by_text('Conception UML terminée',exact=True)).to_be_visible()
    nav(page,'Mes livrables')
    page.get_by_role('button',name='Déposer un livrable').click()
    dialog.get_by_label('Titre').fill('Rapport V1')
    dialog.get_by_label('Description').fill('Première version')
    dialog.get_by_role('button',name='Enregistrer').click()
    expect(page.get_by_text('Rapport V1',exact=True)).to_be_visible()
    page.get_by_role('button',name='Consulter',exact=True).click()
    expect(dialog.get_by_text('Première version',exact=True)).to_be_visible()
    dialog.get_by_role('button',name='Fermer').click()
    nav(page,'Réunions')
    expect(page.locator('.calendar-grid')).to_be_visible()
    if os.environ.get('SCREENSHOT_DIR'): page.screenshot(path=os.path.join(os.environ['SCREENSHOT_DIR'],'calendar.png'))
    expect(page.get_by_role('button',name='Ajouter une réunion')).to_have_count(0)
    page.get_by_role('button',name='Consulter le compte rendu').click()
    expect(dialog.get_by_text('Objectifs',exact=True)).to_be_visible()
    dialog.get_by_role('button',name='Fermer').click()
    nav(page,'Observations')
    expect(page.get_by_text('Le sujet est défini.')).to_be_visible()
    page.locator('.account-toggle').click()
    expect(page.locator('#account-menu')).to_be_visible()
    page.locator('#account-menu').get_by_role('button',name='Déconnexion').click()
    expect(page.get_by_role('heading',name='Connexion')).to_be_visible()
    assert backend.logged_out and len(backend.writes)==2 and not errors, errors
    print('OK : parcours étudiant, popup, formulaires, calendrier en lecture, CSRF et déconnexion')
    ctx.close()

    ctx,page,backend,errors=open_workspace(browser,'enseignant')
    nav(page,'Étudiants suivis')
    page.locator('#stage-select').select_option('2')
    expect(page.get_by_role('heading',name='Catalogue de produits')).to_be_visible()
    page.locator('#stage-select').select_option('1')
    expect(page.get_by_role('heading',name='Application de suivi des demandes')).to_be_visible()
    page.get_by_role('button',name='Valider',exact=True).first.click()
    expect(page.get_by_text('1/3 étapes validées')).to_be_visible()
    page.get_by_role('button',name='Refuser',exact=True).first.click()
    expect(page.get_by_text('Refusée',exact=True)).to_be_visible()
    nav(page,'Réunions')
    page.get_by_role('button',name='Ajouter une réunion').click()
    dialog=page.get_by_role('dialog')
    expect(dialog.get_by_label('Date')).to_have_value('2027-02-10')
    dialog.get_by_label('Sujet').fill('Suivi de conception')
    dialog.get_by_label('Compte rendu').fill('Validation')
    dialog.get_by_role('button',name='Enregistrer').click()
    expect(page.locator('.calendar-meeting-card').filter(has_text='Suivi de conception')).to_be_visible()
    card=page.locator('.calendar-meeting-card').filter(has_text='Suivi de conception')
    card.get_by_role('button',name='Modifier la réunion').click()
    dialog.get_by_label('Sujet').fill('Suivi modifié')
    dialog.get_by_role('button',name='Enregistrer').click()
    card=page.locator('.calendar-meeting-card').filter(has_text='Suivi modifié')
    expect(card).to_be_visible()
    page.once('dialog',lambda confirm: confirm.accept())
    card.get_by_role('button',name='Supprimer la réunion').click()
    expect(card).to_have_count(0)
    page.get_by_role('button',name='Mois suivant').click()
    expect(page.get_by_role('heading',name='Mars 2027',exact=True)).to_be_visible()
    nav(page,'Observations')
    page.get_by_role('button',name='Ajouter une observation').click()
    dialog.get_by_label('Observation',exact=False).fill('Conception vérifiée')
    dialog.get_by_label('Recommandation').fill('Continuer les tests')
    dialog.get_by_role('button',name='Enregistrer').click()
    expect(page.get_by_text('Conception vérifiée',exact=True)).to_be_visible()
    assert len(backend.writes)==6 and not errors, (backend.writes,errors)
    page.locator('#sidebar').get_by_role('button',name='Déconnexion').click()
    expect(page.get_by_role('heading',name='Connexion')).to_be_visible()
    assert backend.logged_out
    print('OK : parcours enseignant, sélection de stage, validation/refus, CRUD réunions et observation')
    ctx.close()

    ctx,page,backend,errors=open_workspace(browser,None)
    expect(page.get_by_role('heading',name='Connexion')).to_be_visible()
    print('OK : session absente, redirection vers la connexion')
    ctx.close()
    browser.close()
