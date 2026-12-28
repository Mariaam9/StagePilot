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
if (document.querySelector("[data-session-name]")) {
    fetch("/api/session").then(r => {
        if (!r.ok || r.redirected) throw new Error("Session indisponible");
        return r.json();
    }).then(s => {
        document.querySelectorAll("[data-session-name]").forEach(el => el.textContent = s.nom || s.email);
        document.querySelectorAll("[data-session-avatar]").forEach(el => {
            el.textContent = (s.nom || s.email).split(/\s+/).map(n => n[0]).slice(0, 2).join("").toUpperCase();
        });
    }).catch(() => {});
}

const ssrTitle = document.getElementById("ssr-page-title");
if (ssrTitle) ssrTitle.textContent = document.title.split(" - ")[0];

document.querySelectorAll(".account-password-toggle").forEach(button => {
    const input = document.getElementById(button.getAttribute("aria-controls"));
    if (!input) return;
    button.hidden = false;
    button.addEventListener("click", () => {
        const visible = input.type === "password";
        input.type = visible ? "text" : "password";
        const label = visible ? "Masquer le mot de passe" : "Afficher le mot de passe";
        button.setAttribute("aria-label", label);
        button.setAttribute("title", label);
        button.setAttribute("aria-pressed", String(visible));
        button.querySelector(".icon").className = "icon " + (visible ? "i-eye-off" : "i-eye");
    });
});
