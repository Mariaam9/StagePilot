// Navigation commune aux vues SSR et CSR.
const sidebar = document.getElementById("sidebar");
const toggleSidebar = document.getElementById("sidebar-toggle");
const accountButton = document.getElementById("account-toggle");
const accountMenu = document.getElementById("account-menu");
function setSidebar(open) {
    if (!sidebar || !toggleSidebar) return;
    sidebar.hidden = !open;
    toggleSidebar.setAttribute("aria-expanded", String(open));
    document.body.classList.toggle("sidebar-closed", !open);
}
if (toggleSidebar) {
    setSidebar(!window.matchMedia("(max-width: 850px)").matches);
    toggleSidebar.addEventListener("click", () => setSidebar(sidebar.hidden));
}
function setAccount(open) {
    if (!accountMenu || !accountButton) return;
    accountMenu.hidden = !open;
    accountButton.setAttribute("aria-expanded", String(open));
}
if (accountButton) {
    accountButton.addEventListener("click", () => setAccount(accountMenu.hidden));
    document.addEventListener("click", e => {
        if (!e.target.closest(".account")) setAccount(false);
    });
    document.addEventListener("keydown", e => {
        if (e.key === "Escape" && !accountMenu.hidden) {
            setAccount(false);
            accountButton.focus();
        }
    });
}
// La session fournit le nom réel, sans exposer d'autres informations.
if (document.querySelector("[data-session-name]")) {
    fetch("/api/session").then(r => {
        if (!r.ok || r.redirected) throw new Error("Session indisponible");
        return r.json();
    }).then(s => {
        document.querySelectorAll("[data-session-name]").forEach(el => el.textContent = s.nom || s.username);
        document.querySelectorAll("[data-session-avatar]").forEach(el => {
            el.textContent = (s.nom || s.username).split(/\s+/).map(n => n[0]).slice(0, 2).join("").toUpperCase();
        });
    }).catch(() => {});
}

const ssrTitle = document.getElementById("ssr-page-title");
if (ssrTitle) ssrTitle.textContent = document.title.split(" - ")[0];
