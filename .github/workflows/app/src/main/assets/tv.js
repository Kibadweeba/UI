(() => {
  const KEY = "northstar-tv-settings";
  if (!localStorage.getItem("tv-init")) {
    localStorage.setItem("tv-init", "1");
    localStorage.setItem(KEY, JSON.stringify({ theme: "chelsea" }));
    location.reload();
    return;
  }
  const css = document.createElement("style");
  css.textContent = ".hero,.recent-shelf,nav,#searchButton,.profile{display:none}" +
    ".main{padding-top:48vh}.app-art img{width:100%;height:100%;object-fit:contain}" +
    "button:focus,select:focus{outline:3px solid #8bd7ff;outline-offset:4px}";
  document.head.append(css);
  const row = document.querySelector("#appRow");
  row.innerHTML = "";
  const copy = row.cloneNode(false);
  row.replaceWith(copy);
  copy.id = "tvApps";
  row.style.display = "none";
  document.body.append(row);
  JSON.parse(TV.apps()).forEach(a => {
    const b = document.createElement("button");
    b.className = "app-tile";
    b.innerHTML = '<span class="app-art"><img alt=""></span><span class="app-name"></span>';
    b.querySelector("img").src = "data:image/png;base64," + a.art;
    b.querySelector(".app-name").textContent = a.name;
    b.onclick = () => TV.open(a.pkg);
    copy.append(b);
  });
  const config = document.querySelector("#appConfigList");
  if (config) config.closest("section").style.display = "none";
  document.addEventListener("keydown", e => {
    if (!e.key.startsWith("Arrow")) return;
    const saver = document.querySelector("#screensaver.open");
    if (saver) return;
    const scope = document.querySelector("#sheetBackdrop.open") || document;
    const items = [...scope.querySelectorAll("button,select")].filter(x => x.offsetParent && !x.disabled);
    const cur = document.activeElement;
    if (!items.includes(cur)) { items[0]?.focus(); return; }
    const c = cur.getBoundingClientRect();
    const horizontal = /Left|Right/.test(e.key), sign = /Right|Down/.test(e.key) ? 1 : -1;
    let best, score = Infinity;
    items.forEach(x => {
      const r = x.getBoundingClientRect();
      const dx = r.x + r.width / 2 - c.x - c.width / 2, dy = r.y + r.height / 2 - c.y - c.height / 2;
      const main = (horizontal ? dx : dy) * sign, side = Math.abs(horizontal ? dy : dx);
      if (x !== cur && main > 5 && main + side * 3 < score) { best = x; score = main + side * 3; }
    });
    if (best) { best.focus(); best.scrollIntoView({ block: "nearest" }); }
  });
  copy.querySelector("button")?.focus();
})();
