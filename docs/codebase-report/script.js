/* =====================================================================
   HealthMate Codebase Report — Interactivity
   ===================================================================== */

document.addEventListener("DOMContentLoaded", () => {

  /* ---- Toggle helpers ---- */

  function toggle(headerEl, bodySelector) {
    const body = headerEl.nextElementSibling;
    if (!body) return;
    headerEl.classList.toggle("open");
    body.classList.toggle("show");
  }

  /* ---- Package-level toggle ---- */
  document.querySelectorAll(".pkg-header").forEach(header => {
    header.addEventListener("click", () => toggle(header));
  });

  /* ---- Class-level toggle ---- */
  document.querySelectorAll(".cls-header").forEach(header => {
    header.addEventListener("click", (e) => {
      e.stopPropagation();
      toggle(header);
    });
  });

  /* ---- Expand All / Collapse All ---- */

  const expandBtn   = document.getElementById("expandAll");
  const collapseBtn = document.getElementById("collapseAll");

  if (expandBtn) {
    expandBtn.addEventListener("click", () => {
      document.querySelectorAll(".pkg-header").forEach(h => {
        h.classList.add("open");
        const body = h.nextElementSibling;
        if (body) body.classList.add("show");
      });
      document.querySelectorAll(".cls-header").forEach(h => {
        h.classList.add("open");
        const body = h.nextElementSibling;
        if (body) body.classList.add("show");
      });
    });
  }

  if (collapseBtn) {
    collapseBtn.addEventListener("click", () => {
      document.querySelectorAll(".pkg-header").forEach(h => {
        h.classList.remove("open");
        const body = h.nextElementSibling;
        if (body) body.classList.remove("show");
      });
      document.querySelectorAll(".cls-header").forEach(h => {
        h.classList.remove("open");
        const body = h.nextElementSibling;
        if (body) body.classList.remove("show");
      });
    });
  }

  /* ---- Live search / filter ---- */

  const searchInput = document.getElementById("searchInput");
  if (searchInput) {
    searchInput.addEventListener("input", () => {
      const query = searchInput.value.toLowerCase().trim();
      document.querySelectorAll(".pkg-item").forEach(pkg => {
        const pkgName = pkg.querySelector(".pkg-name")?.textContent.toLowerCase() || "";
        const classes  = pkg.querySelectorAll(".cls-item");
        let pkgMatch = pkgName.includes(query);
        let anyClassMatch = false;

        classes.forEach(cls => {
          const clsName = cls.querySelector(".cls-name")?.textContent.toLowerCase() || "";
          const methods = cls.querySelectorAll(".method-list li");
          let methodMatch = false;
          methods.forEach(m => {
            if (m.textContent.toLowerCase().includes(query)) methodMatch = true;
          });
          const clsMatch = clsName.includes(query) || methodMatch;
          cls.style.display = (query === "" || clsMatch || pkgMatch) ? "" : "none";
          if (clsMatch) anyClassMatch = true;
        });

        pkg.style.display = (query === "" || pkgMatch || anyClassMatch) ? "" : "none";

        // Auto-expand matching packages
        if (query !== "" && (pkgMatch || anyClassMatch)) {
          const header = pkg.querySelector(".pkg-header");
          const body   = pkg.querySelector(".pkg-body");
          if (header) header.classList.add("open");
          if (body) body.classList.add("show");
        }
      });
    });
  }
});

