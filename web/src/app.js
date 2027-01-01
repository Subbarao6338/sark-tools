(() => {
  const FAV_KEY = "sark_web_favorites_v1";
  let currentTab = "all";
  let query = "";
  let telugu = false;
  let activeToolId = null;
  let favorites = new Set(JSON.parse(localStorage.getItem(FAV_KEY) || '["unit_converter","sys_dashboard","sha256_hash"]'));

  const saveFavs = () => localStorage.setItem(FAV_KEY, JSON.stringify([...favorites]));
  const esc = (s) => String(s ?? "").replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));

  const TOOLS = [
    // ---- Sark System Tools (web-safe browser diagnostics) ----
    {
      id: "sys_dashboard", suite: "sys",
      title: "System Diagnostics Dashboard", te: "సిస్టమ్ డయాగ్నస్టిక్స్ డాష్‌బోర్డ్",
      desc: "CPU cores, RAM, screen, OS/browser, network, storage & battery snapshot.",
      render: (root) => {
        const nav = navigator;
        const rows = [
          ["Platform", nav.platform || "Unknown"],
          ["User Agent", nav.userAgent],
          ["Logical CPU Cores", nav.hardwareConcurrency || "N/A"],
          ["Device Memory (GB)", nav.deviceMemory ? `~${nav.deviceMemory} GB` : "N/A"],
          ["Screen Resolution", `${screen.width} × ${screen.height}`],
          ["Viewport", `${window.innerWidth} × ${window.innerHeight}`],
          ["Pixel Ratio (DPR)", window.devicePixelRatio || 1],
          ["Color Depth", `${screen.colorDepth}-bit`],
          ["Language", nav.language],
          ["Timezone", Intl.DateTimeFormat().resolvedOptions().timeZone],
          ["Online Status", nav.onLine ? "Online" : "Offline"]
        ];
        root.innerHTML = `<table class="kv-table">${rows.map(([k, v]) => `<tr><td>${esc(k)}</td><td>${esc(v)}</td></tr>`).join("")}</table>
          <div class="row" style="margin-top:12px"><button class="action-btn primary" id="sys-copy-btn">Copy JSON Report</button><button class="action-btn" id="sys-dl-btn">Download JSON</button></div>`;
        const json = JSON.stringify(Object.fromEntries(rows), null, 2);
        root.querySelector("#sys-copy-btn").onclick = () => navigator.clipboard?.writeText(json);
        root.querySelector("#sys-dl-btn").onclick = () => {
          const a = document.createElement("a");
          a.href = URL.createObjectURL(new Blob([json], { type: "application/json" }));
          a.download = "sark-system-report.json";
          a.click();
        };
      }
    },
    {
      id: "sys_network", suite: "sys",
      title: "Network & Connection Info", te: "నెట్‌వర్క్ సమాచారం",
      desc: "Effective connection type, downlink estimate, RTT & online status.",
      render: (root) => {
        const c = navigator.connection || navigator.mozConnection || navigator.webkitConnection;
        const rows = [
          ["Status", navigator.onLine ? "Online" : "Offline"],
          ["Effective Type", c?.effectiveType || "Unavailable"],
          ["Downlink (Mbps)", c?.downlink != null ? `${c.downlink} Mbps` : "Unavailable"],
          ["RTT (ms)", c?.rtt != null ? `${c.rtt} ms` : "Unavailable"],
          ["Save Data", c?.saveData ? "Enabled" : "Off"],
          ["Origin", location.origin]
        ];
        root.innerHTML = `<table class="kv-table">${rows.map(([k, v]) => `<tr><td>${esc(k)}</td><td>${esc(v)}</td></tr>`).join("")}</table>`;
      }
    },
    {
      id: "sys_gpu", suite: "sys",
      title: "GPU & WebGL Inspector", te: "GPU & WebGL సమాచారం",
      desc: "Inspect WebGL renderer, vendor, shader versions & max texture size.",
      render: (root) => {
        const canvas = document.createElement("canvas");
        const gl = canvas.getContext("webgl2") || canvas.getContext("webgl");
        if (!gl) { root.innerHTML = "<p>WebGL not supported in this browser.</p>"; return; }
        const dbg = gl.getExtension("WEBGL_debug_renderer_info");
        const rows = [
          ["WebGL Version", gl.getParameter(gl.VERSION)],
          ["GLSL Version", gl.getParameter(gl.SHADING_LANGUAGE_VERSION)],
          ["Vendor", dbg ? gl.getParameter(dbg.UNMASKED_VENDOR_WEBGL) : gl.getParameter(gl.VENDOR)],
          ["Renderer", dbg ? gl.getParameter(dbg.UNMASKED_RENDERER_WEBGL) : gl.getParameter(gl.RENDERER)],
          ["Max Texture Size", gl.getParameter(gl.MAX_TEXTURE_SIZE)]
        ];
        root.innerHTML = `<table class="kv-table">${rows.map(([k, v]) => `<tr><td>${esc(k)}</td><td>${esc(v)}</td></tr>`).join("")}</table>`;
      }
    },
    {
      id: "sys_storage_battery", suite: "sys",
      title: "Storage & Battery API", te: "స్టోరేజ్ & బ్యాటరీ",
      desc: "Browser storage quota usage and live Battery Status API if available.",
      render: async (root) => {
        root.innerHTML = "<p>Querying browser APIs…</p>";
        const rows = [];
        if (navigator.storage?.estimate) {
          const est = await navigator.storage.estimate();
          const fmt = (b) => b > 1e9 ? `${(b / 1e9).toFixed(2)} GB` : `${(b / 1e6).toFixed(2)} MB`;
          rows.push(["Storage Usage", fmt(est.usage || 0)]);
          rows.push(["Storage Quota", fmt(est.quota || 0)]);
        } else {
          rows.push(["Storage API", "Not supported"]);
        }
        if (navigator.getBattery) {
          try {
            const b = await navigator.getBattery();
            rows.push(["Battery Level", `${Math.round(b.level * 100)}%`]);
            rows.push(["Charging", b.charging ? "Yes" : "No"]);
          } catch { rows.push(["Battery API", "Blocked"]); }
        } else {
          rows.push(["Battery API", "Not supported in this browser"]);
        }
        root.innerHTML = `<table class="kv-table">${rows.map(([k, v]) => `<tr><td>${esc(k)}</td><td>${esc(v)}</td></tr>`).join("")}</table>`;
      }
    },
    {
      id: "sys_dead_pixel", suite: "sys",
      title: "Display / Dead Pixel Test", te: "డిస్‌ప్లే పరీక్ష",
      desc: "Full-screen solid color cycler (Red, Green, Blue, White, Black).",
      render: (root) => {
        const colors = ["#ff0000", "#00ff00", "#0000ff", "#ffffff", "#000000", "#808080"];
        root.innerHTML = `<p>Click below to launch full-screen test. Click anywhere to cycle colors; press Esc to exit.</p>
          <button class="action-btn primary" id="dp-start">Launch Full-Screen Test</button>`;
        root.querySelector("#dp-start").onclick = () => {
          let i = 0;
          const ov = document.createElement("div");
          ov.style.cssText = `position:fixed;inset:0;z-index:9999;background:${colors[0]};cursor:pointer;display:grid;place-items:end center;padding:20px;color:#fff;font-weight:700;`;
          ov.textContent = "Click to cycle (1/6) • Esc to close";
          const close = () => { ov.remove(); document.removeEventListener("keydown", onKey); };
          const onKey = (e) => { if (e.key === "Escape") close(); };
          ov.onclick = () => {
            i++;
            if (i >= colors.length) { close(); return; }
            ov.style.background = colors[i];
            ov.style.color = colors[i] === "#ffffff" ? "#000" : "#fff";
            ov.textContent = `Click to cycle (${i + 1}/6) • Esc to close`;
          };
          document.addEventListener("keydown", onKey);
          document.body.appendChild(ov);
        };
      }
    },

    // ---- Sark Tools (Everyday, Converters & Dev Utilities) ----
    {
      id: "unit_converter", suite: "tools",
      title: "Unit Converter (Length)", te: "యూనిట్ కన్వర్టర్",
      desc: "Convert meters, kilometers, miles, feet, inches & centimeters.",
      render: (root) => {
        const factors = { m: 1, km: 1000, cm: 0.01, mi: 1609.344, ft: 0.3048, in: 0.0254 };
        root.innerHTML = `<div class="row">
            <div class="field"><label>Value</label><input id="u-val" type="number" value="1" step="any" /></div>
            <div class="field"><label>From</label><select id="u-from">${Object.keys(factors).map((u) => `<option>${u}</option>`).join("")}</select></div>
          </div><div id="u-out" class="mono-out"></div>`;
        const update = () => {
          const v = parseFloat(root.querySelector("#u-val").value) || 0;
          const base = v * factors[root.querySelector("#u-from").value];
          root.querySelector("#u-out").textContent = Object.entries(factors).map(([u, f]) => `${(base / f).toFixed(4)} ${u}`).join("\n");
        };
        root.querySelector("#u-val").oninput = update;
        root.querySelector("#u-from").onchange = update;
        update();
      }
    },
    {
      id: "temp_converter", suite: "tools",
      title: "Temperature Converter", te: "ఉష్ణోగ్రత కన్వర్టర్",
      desc: "Instant Celsius, Fahrenheit & Kelvin conversion.",
      render: (root) => {
        root.innerHTML = `<div class="row">
          <div class="field"><label>Value</label><input id="t-val" type="number" value="25" step="any" /></div>
          <div class="field"><label>Scale</label><select id="t-scale"><option value="c">Celsius (°C)</option><option value="f">Fahrenheit (°F)</option><option value="k">Kelvin (K)</option></select></div>
        </div><div id="t-out" class="mono-out"></div>`;
        const update = () => {
          const v = parseFloat(root.querySelector("#t-val").value) || 0;
          const s = root.querySelector("#t-scale").value;
          const c = s === "c" ? v : s === "f" ? (v - 32) * 5 / 9 : v - 273.15;
          root.querySelector("#t-out").textContent = `${c.toFixed(2)} °C\n${(c * 9 / 5 + 32).toFixed(2)} °F\n${(c + 273.15).toFixed(2)} K`;
        };
        root.querySelector("#t-val").oninput = update;
        root.querySelector("#t-scale").onchange = update;
        update();
      }
    },
    {
      id: "emi_calculator", suite: "tools",
      title: "EMI Calculator", te: "EMI క్యాలిక్యులేటర్",
      desc: "Monthly loan installment, total interest & total payment.",
      render: (root) => {
        root.innerHTML = `<div class="row">
          <div class="field"><label>Principal</label><input id="e-p" type="number" value="500000" /></div>
          <div class="field"><label>Annual Rate (%)</label><input id="e-r" type="number" value="8.5" step="0.1" /></div>
          <div class="field"><label>Tenure (Months)</label><input id="e-n" type="number" value="60" /></div>
        </div><div id="e-out" class="mono-out"></div>`;
        const update = () => {
          const P = parseFloat(root.querySelector("#e-p").value) || 0;
          const r = (parseFloat(root.querySelector("#e-r").value) || 0) / 1200;
          const n = parseInt(root.querySelector("#e-n").value, 10) || 1;
          const emi = r === 0 ? P / n : (P * r * Math.pow(1 + r, n)) / (Math.pow(1 + r, n) - 1);
          const total = emi * n;
          root.querySelector("#e-out").textContent = `Monthly EMI:    ${emi.toFixed(2)}\nTotal Interest: ${(total - P).toFixed(2)}\nTotal Payable:  ${total.toFixed(2)}`;
        };
        ["#e-p", "#e-r", "#e-n"].forEach((sel) => (root.querySelector(sel).oninput = update));
        update();
      }
    },
    {
      id: "base64_tool", suite: "tools",
      title: "Base64 Encode / Decode", te: "Base64 ఎన్‌కోడ్ / డీకోడ్",
      desc: "UTF-8 safe Base64 encoder and decoder.",
      render: (root) => {
        root.innerHTML = `<div class="field"><label>Input</label><textarea id="b-in">Hello Sark Tools!</textarea></div>
          <div class="row"><button class="action-btn primary" id="b-enc">Encode</button><button class="action-btn" id="b-dec">Decode</button></div>
          <div id="b-out" class="mono-out"></div>`;
        const inp = root.querySelector("#b-in"), out = root.querySelector("#b-out");
        root.querySelector("#b-enc").onclick = () => {
          try { out.textContent = btoa(unescape(encodeURIComponent(inp.value))); } catch (e) { out.textContent = String(e); }
        };
        root.querySelector("#b-dec").onclick = () => {
          try { out.textContent = decodeURIComponent(escape(atob(inp.value.trim()))); } catch (e) { out.textContent = "Invalid Base64: " + e.message; }
        };
      }
    },
    {
      id: "sha256_hash", suite: "tools",
      title: "SHA-256 / SHA-512 Hash", te: "SHA-256 హాష్",
      desc: "Client-side cryptographic hashing via Web Crypto API.",
      render: (root) => {
        root.innerHTML = `<div class="field"><label>Text to hash</label><textarea id="h-in">sark-tools</textarea></div>
          <div class="row"><button class="action-btn primary" id="h-go">Compute Hashes</button></div>
          <div id="h-out" class="mono-out"></div>`;
        const run = async () => {
          const data = new TextEncoder().encode(root.querySelector("#h-in").value);
          const hex = (buf) => [...new Uint8Array(buf)].map((b) => b.toString(16).padStart(2, "0")).join("");
          const s256 = hex(await crypto.subtle.digest("SHA-256", data));
          const s512 = hex(await crypto.subtle.digest("SHA-512", data));
          root.querySelector("#h-out").textContent = `SHA-256:\n${s256}\n\nSHA-512:\n${s512}`;
        };
        root.querySelector("#h-go").onclick = run;
        run();
      }
    },
    {
      id: "json_formatter", suite: "tools",
      title: "JSON Formatter & Validator", te: "JSON ఫార్మాటర్",
      desc: "Pretty-print, minify & validate JSON payloads instantly.",
      render: (root) => {
        root.innerHTML = `<div class="field"><label>JSON Input</label><textarea id="j-in">{"name":"Sark Tools","unified":true,"platforms":["android","linux","windows","web"]}</textarea></div>
          <div class="row"><button class="action-btn primary" id="j-fmt">Format</button><button class="action-btn" id="j-min">Minify</button></div>
          <div id="j-out" class="mono-out"></div>`;
        const inp = root.querySelector("#j-in"), out = root.querySelector("#j-out");
        root.querySelector("#j-fmt").onclick = () => { try { out.textContent = JSON.stringify(JSON.parse(inp.value), null, 2); } catch (e) { out.textContent = "Invalid JSON: " + e.message; } };
        root.querySelector("#j-min").onclick = () => { try { out.textContent = JSON.stringify(JSON.parse(inp.value)); } catch (e) { out.textContent = "Invalid JSON: " + e.message; } };
      }
    },
    {
      id: "uuid_gen", suite: "tools",
      title: "UUID v4 Generator", te: "UUID జెనరేటర్",
      desc: "Generate cryptographically random UUID v4 identifiers.",
      render: (root) => {
        root.innerHTML = `<div class="row"><button class="action-btn primary" id="uu-one">Generate 5 UUIDs</button></div><div id="uu-out" class="mono-out"></div>`;
        const gen = () => {
          root.querySelector("#uu-out").textContent = Array.from({ length: 5 }, () => crypto.randomUUID()).join("\n");
        };
        root.querySelector("#uu-one").onclick = gen;
        gen();
      }
    },
    {
      id: "date_diff", suite: "tools",
      title: "Date Difference Calculator", te: "తేదీ క్యాలిక్యులేటర్",
      desc: "Calculate exact days, weeks & approximate months between two dates.",
      render: (root) => {
        const today = new Date().toISOString().slice(0, 10);
        root.innerHTML = `<div class="row">
          <div class="field"><label>Start Date</label><input id="d-a" type="date" value="${today}" /></div>
          <div class="field"><label>End Date</label><input id="d-b" type="date" value="2027-12-31" /></div>
        </div><div id="d-out" class="mono-out"></div>`;
        const update = () => {
          const a = new Date(root.querySelector("#d-a").value);
          const b = new Date(root.querySelector("#d-b").value);
          const days = Math.round(Math.abs(b - a) / 86400000);
          root.querySelector("#d-out").textContent = `${days} days\n${(days / 7).toFixed(1)} weeks\n${(days / 30.44).toFixed(1)} months (approx.)`;
        };
        root.querySelector("#d-a").onchange = update;
        root.querySelector("#d-b").onchange = update;
        update();
      }
    },
    {
      id: "password_audit", suite: "tools",
      title: "Password Strength Auditor", te: "పాస్‌వర్డ్ తనిఖీ",
      desc: "Estimate entropy bits and character pool strength locally.",
      render: (root) => {
        root.innerHTML = `<div class="field"><label>Password (never leaves browser)</label><input id="pw-in" type="text" placeholder="Type a password to test…" /></div>
          <div id="pw-out" class="mono-out"></div>`;
        const update = () => {
          const p = root.querySelector("#pw-in").value;
          let pool = 0;
          if (/[a-z]/.test(p)) pool += 26;
          if (/[A-Z]/.test(p)) pool += 26;
          if (/\d/.test(p)) pool += 10;
          if (/[^a-zA-Z0-9]/.test(p)) pool += 32;
          const entropy = p.length && pool ? (p.length * Math.log2(pool)) : 0;
          const rating = entropy < 36 ? "Weak" : entropy < 60 ? "Fair" : entropy < 80 ? "Strong" : "Very Strong";
          root.querySelector("#pw-out").textContent = `Length: ${p.length} chars\nPool size: ${pool}\nEntropy: ${entropy.toFixed(1)} bits\nRating: ${rating}`;
        };
        root.querySelector("#pw-in").oninput = update;
        update();
      }
    }
  ];

  const gridEl = document.getElementById("tool-grid");
  const panelEl = document.getElementById("active-panel");
  const panelBody = document.getElementById("panel-body");
  const panelTitle = document.getElementById("panel-title");
  const panelBadge = document.getElementById("panel-badge");
  const favBtn = document.getElementById("fav-btn");

  function renderGrid() {
    const q = query.trim().toLowerCase();
    const list = TOOLS.filter((t) => {
      if (currentTab === "tools" && t.suite !== "tools") return false;
      if (currentTab === "sys" && t.suite !== "sys") return false;
      if (currentTab === "favorites" && !favorites.has(t.id)) return false;
      if (!q) return true;
      return `${t.title} ${t.te} ${t.desc} ${t.id}`.toLowerCase().includes(q);
    });
    gridEl.innerHTML = list.length ? list.map((t) => `
      <article class="card" data-id="${t.id}">
        <div class="card-head">
          <h3>${esc(telugu ? t.te : t.title)}</h3>
          <span class="badge ${t.suite === "sys" ? "sys" : ""}">${t.suite === "sys" ? "System" : "Tool"}</span>
        </div>
        <p>${esc(t.desc)}</p>
      </article>
    `).join("") : `<p style="color:var(--muted)">No matching tools found.</p>`;
    gridEl.querySelectorAll(".card").forEach((c) => {
      c.onclick = () => openTool(c.dataset.id);
    });
  }

  function openTool(id) {
    const tool = TOOLS.find((t) => t.id === id);
    if (!tool) return;
    activeToolId = id;
    gridEl.classList.add("hidden");
    panelEl.classList.remove("hidden");
    panelTitle.textContent = telugu ? tool.te : tool.title;
    panelBadge.textContent = tool.suite === "sys" ? "System Tool" : "Sark Tool";
    panelBadge.className = `badge ${tool.suite === "sys" ? "sys" : ""}`;
    favBtn.textContent = favorites.has(id) ? "★" : "☆";
    panelBody.innerHTML = "";
    tool.render(panelBody);
  }

  document.getElementById("back-btn").onclick = () => {
    activeToolId = null;
    panelEl.classList.add("hidden");
    gridEl.classList.remove("hidden");
    renderGrid();
  };

  favBtn.onclick = () => {
    if (!activeToolId) return;
    if (favorites.has(activeToolId)) favorites.delete(activeToolId);
    else favorites.add(activeToolId);
    saveFavs();
    favBtn.textContent = favorites.has(activeToolId) ? "★" : "☆";
  };

  document.querySelectorAll(".tab").forEach((btn) => {
    btn.onclick = () => {
      document.querySelectorAll(".tab").forEach((b) => b.classList.remove("active"));
      btn.classList.add("active");
      currentTab = btn.dataset.tab;
      activeToolId = null;
      panelEl.classList.add("hidden");
      gridEl.classList.remove("hidden");
      renderGrid();
    };
  });

  document.getElementById("search-input").oninput = (e) => { query = e.target.value; if (!activeToolId) renderGrid(); };
  document.getElementById("theme-toggle").onclick = () => document.body.classList.toggle("light");
  document.getElementById("lang-toggle").onclick = () => {
    telugu = !telugu;
    document.getElementById("app-title").textContent = telugu ? "సార్క్ టూల్స్ & సిస్టమ్ టూల్స్" : "Sark Tools Suite";
    renderGrid();
    if (activeToolId) openTool(activeToolId);
  };

  renderGrid();
})();
