(function () {
  "use strict";

  const ADMIN_EMAIL = "greenproperties800@gmail.com";
  const RECOVERY_PHONES = ["+923008006322", "03008006322", "923008006322"];
  const DEFAULT_ADMIN_PIN = "800632";

  const FIREBASE_CONFIG = {
    apiKey: "AIzaSyCBOWHUzj4uW44IzA1R60tHECGVdNPOYZE",
    authDomain: "gen-lang-client-0610026043.firebaseapp.com",
    projectId: "gen-lang-client-0610026043",
    storageBucket: "gen-lang-client-0610026043.firebasestorage.app",
    messagingSenderId: "180236749982",
    appId: "1:180236749982:android:0f9ebad2063da41f3b3f8f"
  };
  const FIRESTORE_DB_ID = "ai-studio-android-greenpro-272b23b3-72fa-4318-9019-17179ace247b";

  const DEFAULT_SEED = {
    societies: [
      {
        id: "al_rehman_garden_phase_2",
        name: "AL REHMAN GARDEN PHASE 2",
        city: "Lahore",
        description: "Premier gated community on Main Sharaqpur Road near Faizpur Interchange M-2 Motorway with underground utilities, grand mosque, and 24/7 security.",
        comingSoon: false,
        approvalAuthority: "LDA Approved",
        nocNumber: "LDA/DMP-II/3248-ARG2",
        registryOffice: "Al Rehman Developers Transfer Wing, Main Sharaqpur Road, Lahore",
        helpline: "+923008006322",
        agentName: "Usman Malik",
        agentPhone: "+923008006322",
        agentDesignation: "Senior Society Desk Lead",
        developedBlocks: ["Block A", "Block B", "Block C", "Block D", "Block E", "Executive Block"],
        underDevelopedBlocks: ["Block F Extension", "Block G", "Overseas Enclave"],
        residentialTypes: ["PLOT", "HOUSE"],
        commercialTypes: ["PLOT", "SHOP", "PLAZA"],
        residentialSizes: ["3 Marla", "3.5 Marla", "5 Marla", "7 Marla", "10 Marla", "1 Kanal"],
        commercialSizes: ["2 Marla", "4 Marla", "5 Marla", "8 Marla"]
      },
      {
        id: "lahore_motorway_city",
        name: "Lahore Motorway City",
        city: "Lahore",
        description: "Rapidly developing residential & commercial hub at Kot Abdul Malik / M-2 Motorway Interchange offering developed possession plots and easy installment plans.",
        comingSoon: false,
        approvalAuthority: "TMA Approved",
        nocNumber: "TMA/FS-LMC/1194-2024",
        registryOffice: "LMC Head Transfer Office, Main Boulevard, Kot Abdul Malik, Lahore",
        helpline: "+923008006322",
        agentName: "Hamza Tariq",
        agentPhone: "+923218006322",
        agentDesignation: "LMC Verification Officer",
        developedBlocks: ["A Block", "B Block", "Tulip Block", "Executive Block"],
        underDevelopedBlocks: ["Jasmine Block", "Rose Extension", "Commercial Broadway"],
        residentialTypes: ["PLOT", "HOUSE"],
        commercialTypes: ["PLOT", "SHOP", "PLAZA"],
        residentialSizes: ["3 Marla", "5 Marla", "8 Marla", "10 Marla", "1 Kanal"],
        commercialSizes: ["2 Marla", "4 Marla", "8 Marla"]
      },
      {
        id: "dha_lahore",
        name: "Defence Housing Authority Lahore (DHA)",
        city: "Lahore",
        description: "Pakistan's flagship luxury residential and commercial authority across Phases 1 to 10. Official Green Properties Escrow Desk launching soon.",
        comingSoon: true,
        approvalAuthority: "DHA Autonomous",
        nocNumber: "DHA-LHR-AUTONOMOUS-ACT",
        registryOffice: "DHA Main Complex, Phase 6, Lahore",
        helpline: "+923008006322",
        agentName: "Usman Malik",
        agentPhone: "+923008006322",
        agentDesignation: "DHA Desk Director",
        developedBlocks: ["Phase 5", "Phase 6", "Phase 7", "Phase 8"],
        underDevelopedBlocks: ["Phase 9 Prism", "Phase 10"],
        residentialTypes: ["PLOT", "HOUSE"],
        commercialTypes: ["PLOT", "SHOP", "PLAZA"],
        residentialSizes: ["5 Marla", "10 Marla", "1 Kanal", "2 Kanal"],
        commercialSizes: ["4 Marla", "8 Marla"]
      }
    ],
    approvedProperties: [
      {
        id: "seed_arg2_house_5m",
        societyId: "al_rehman_garden_phase_2",
        societyName: "AL REHMAN GARDEN PHASE 2",
        purpose: "SELL",
        blockTier: "DEVELOPED",
        blockName: "Block B",
        zone: "RESIDENTIAL",
        propertyType: "HOUSE",
        sizeLabel: "5 Marla",
        plotNumber: "House 142-B",
        pricePkr: 16500000,
        landCostPkr: 0,
        developmentChargesPkr: 0,
        totalBookingPricePkr: 0,
        paidAmountPkr: 0,
        mapsUrl: "https://maps.google.com/?q=31.6088,74.2254",
        description: "Brand new double-story modern designer villa near central park and grand mosque. 4 bedrooms with attached baths, solid woodwork, and registry/inteqal ready.",
        coverSampleKey: "sample_villa",
        approvalStatus: "APPROVED"
      },
      {
        id: "seed_arg2_plot_overseas_5m",
        societyId: "al_rehman_garden_phase_2",
        societyName: "AL REHMAN GARDEN PHASE 2",
        purpose: "SELL",
        blockTier: "UNDER_DEVELOPED",
        blockName: "Overseas Enclave",
        zone: "RESIDENTIAL",
        propertyType: "PLOT",
        sizeLabel: "5 Marla",
        plotNumber: "File OE-884",
        pricePkr: 3450000,
        landCostPkr: 2450000,
        developmentChargesPkr: 1000000,
        totalBookingPricePkr: 3450000,
        paidAmountPkr: 1850000,
        mapsUrl: "https://maps.google.com/?q=31.6112,74.2219",
        description: "Balloted Overseas Enclave 5 Marla residential file on 40ft road. Clean installment ledger verified by Green Properties Agency Desk.",
        coverSampleKey: "sample_plot",
        approvalStatus: "APPROVED"
      },
      {
        id: "seed_lmc_plaza_4m",
        societyId: "lahore_motorway_city",
        societyName: "Lahore Motorway City",
        purpose: "SELL",
        blockTier: "DEVELOPED",
        blockName: "Executive Block",
        zone: "COMMERCIAL",
        propertyType: "PLAZA",
        sizeLabel: "4 Marla",
        plotNumber: "Plaza 19-C",
        pricePkr: 32000000,
        landCostPkr: 0,
        developmentChargesPkr: 0,
        totalBookingPricePkr: 0,
        paidAmountPkr: 0,
        mapsUrl: "https://maps.google.com/?q=31.6441,74.2571",
        description: "Main Boulevard 4 Marla Commercial Plaza with 3-floor rental yield and dedicated parking apron right off M-2 Motorway.",
        coverSampleKey: "sample_commercial",
        approvalStatus: "APPROVED"
      }
    ]
  };

  let fb = null;
  let fbUnsubs = [];

  const state = {
    activeTab: "marketplace",
    adminSection: "overview",
    adminUnlocked: false,
    userUid: null,
    userEmail: "Guest",
    userName: "Guest",
    isAdminAccount: false,
    societies: [],
    blockConfigs: [],
    approvedProperties: [],
    allProperties: [],
    leads: [],
    filters: {
      societyQuery: "",
      societyId: "",
      purpose: "",
      blockTier: "",
      blockName: "",
      zone: "",
      propertyType: "",
      sizeLabel: "",
      sort: "LATEST"
    }
  };

  let deferredInstallPrompt = null;
  window.addEventListener("beforeinstallprompt", (e) => {
    e.preventDefault();
    deferredInstallPrompt = e;
    const btn = document.getElementById("installPwaBtn");
    if (btn) btn.classList.remove("hidden");
  });

  if ("serviceWorker" in navigator) {
    navigator.serviceWorker.register("./sw.js").catch(() => {});
  }

  function el(tag, attrs, children) {
    const node = document.createElement(tag);
    if (attrs) {
      Object.keys(attrs).forEach((k) => {
        if (k === "className") node.className = attrs[k];
        else if (k === "textContent") node.textContent = attrs[k];
        else if (k.startsWith("on") && typeof attrs[k] === "function") {
          node.addEventListener(k.slice(2).toLowerCase(), attrs[k]);
        } else if (attrs[k] !== undefined && attrs[k] !== null) {
          node.setAttribute(k, String(attrs[k]));
        }
      });
    }
    if (Array.isArray(children)) {
      children.forEach((c) => {
        if (c !== null && c !== undefined) {
          node.appendChild(typeof c === "string" ? document.createTextNode(c) : c);
        }
      });
    } else if (typeof children === "string") {
      node.textContent = children;
    }
    return node;
  }

  function formatPkr(amount) {
    const n = Number(amount || 0);
    if (n <= 0) return "PKR 0";
    if (n >= 10000000) return "PKR " + (n / 10000000).toFixed(2).replace(/\.?0+$/, "") + " Crore";
    if (n >= 100000) return "PKR " + (n / 100000).toFixed(2).replace(/\.?0+$/, "") + " Lac";
    return "PKR " + n.toLocaleString("en-US");
  }

  function showToast(msg) {
    const t = document.getElementById("toastRoot");
    if (!t) return;
    t.textContent = msg;
    t.classList.remove("hidden");
    setTimeout(() => t.classList.add("hidden"), 3200);
  }

  function openModal(contentNode) {
    const root = document.getElementById("modalRoot");
    root.textContent = "";
    root.appendChild(contentNode);
    root.classList.remove("hidden");
  }

  function closeModal() {
    const root = document.getElementById("modalRoot");
    root.classList.add("hidden");
    root.textContent = "";
  }

  function getSampleImage(prop) {
    if (prop.coverSampleKey === "sample_villa" || prop.propertyType === "HOUSE") return "img/villa.jpg";
    if (prop.coverSampleKey === "sample_commercial" || prop.propertyType === "SHOP" || prop.propertyType === "PLAZA") return "img/commercial.jpg";
    return "img/plot.jpg";
  }

  // Called by Android WebView whenever Firestore state updates
  window.updateGreenPropsState = function (jsonStr) {
    try {
      const payload = typeof jsonStr === "string" ? JSON.parse(jsonStr) : jsonStr;
      state.userEmail = payload.userEmail || state.userEmail;
      state.userName = payload.userName || state.userName;
      state.isAdminAccount = Boolean(payload.isAdminAccount);
      state.societies = payload.societies || [];
      state.blockConfigs = payload.blockConfigs || [];
      state.approvedProperties = payload.approvedProperties || [];
      state.allProperties = payload.allProperties || [];
      state.leads = payload.leads || [];
      render();
    } catch (err) {
      console.error("Failed to sync state", err);
    }
  };

  function hasBridge() {
    return typeof window.GreenPropsBridge !== "undefined";
  }

  function clearFbListeners() {
    fbUnsubs.forEach((u) => { try { u(); } catch (_) {} });
    fbUnsubs = [];
  }

  async function initStandaloneFirebase() {
    if (hasBridge()) return;
    try {
      const [appMod, authMod, fsMod] = await Promise.all([
        import("https://www.gstatic.com/firebasejs/10.14.1/firebase-app.js"),
        import("https://www.gstatic.com/firebasejs/10.14.1/firebase-auth.js"),
        import("https://www.gstatic.com/firebasejs/10.14.1/firebase-firestore.js")
      ]);
      const app = appMod.initializeApp(FIREBASE_CONFIG);
      const auth = authMod.getAuth(app);
      const db = fsMod.getFirestore(app, FIRESTORE_DB_ID);
      fb = { app, auth, db, authMod, fsMod };

      const authBtn = document.getElementById("webAuthBtn");
      if (authBtn) {
        authBtn.classList.remove("hidden");
        authBtn.addEventListener("click", async () => {
          if (auth.currentUser) {
            await authMod.signOut(auth);
            state.adminUnlocked = false;
            showToast("Signed out.");
          } else {
            try {
              const provider = new authMod.GoogleAuthProvider();
              await authMod.signInWithPopup(auth, provider);
              showToast("Signed in with Google!");
            } catch (err) {
              if (err && err.code === "auth/unauthorized-domain") {
                showToast("Authorize this domain in Firebase Console -> Auth -> Authorized domains.");
              } else {
                showToast("Google Sign-In failed: " + ((err && err.message) || "Try again"));
              }
            }
          }
        });
      }

      authMod.onAuthStateChanged(auth, (user) => {
        clearFbListeners();
        if (!user) {
          state.userUid = null;
          state.userEmail = "Guest";
          state.userName = "Guest";
          state.isAdminAccount = false;
          state.adminUnlocked = false;
          state.societies = DEFAULT_SEED.societies;
          state.approvedProperties = DEFAULT_SEED.approvedProperties;
          state.allProperties = [];
          state.leads = [];
          render();
          return;
        }

        state.userUid = user.uid;
        state.userEmail = user.email || "Signed In";
        state.userName = user.displayName || (state.userEmail.split("@")[0]);
        state.isAdminAccount = Boolean(user.emailVerified && user.email === ADMIN_EMAIL);

        fbUnsubs.push(
          fsMod.onSnapshot(fsMod.collection(db, "societies"), (snap) => {
            const list = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
            state.societies = list.length ? list : DEFAULT_SEED.societies;
            render();
          }, () => {})
        );

        fbUnsubs.push(
          fsMod.onSnapshot(
            fsMod.query(fsMod.collection(db, "properties"), fsMod.where("approvalStatus", "==", "APPROVED")),
            (snap) => {
              const list = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
              state.approvedProperties = list.length ? list : DEFAULT_SEED.approvedProperties;
              render();
            },
            () => {}
          )
        );

        if (state.isAdminAccount) {
          fbUnsubs.push(
            fsMod.onSnapshot(fsMod.collection(db, "properties"), (snap) => {
              state.allProperties = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
              render();
            }, () => {})
          );
          fbUnsubs.push(
            fsMod.onSnapshot(fsMod.collection(db, "leads"), (snap) => {
              state.leads = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
              render();
            }, () => {})
          );
        }
        render();
      });
    } catch (_) {
      // Offline or CDN unreachable: default seed catalog remains interactive
    }
  }

  function render() {
    const badge = document.getElementById("userBadge");
    if (badge) {
      badge.textContent = state.isAdminAccount ? "Admin (" + state.userEmail + ")" : state.userEmail;
    }

    const authBtn = document.getElementById("webAuthBtn");
    if (authBtn && !hasBridge()) {
      authBtn.classList.remove("hidden");
      authBtn.textContent = state.userUid ? "Sign Out" : "Google Sign-In";
    }

    document.querySelectorAll(".nav-tab").forEach((btn) => {
      btn.classList.toggle("active", btn.getAttribute("data-tab") === state.activeTab);
    });

    const adminBtn = document.getElementById("adminGateBtn");
    if (adminBtn) adminBtn.classList.toggle("active", state.activeTab === "admin");

    const sellZone = document.getElementById("bottomSellZone");
    if (sellZone) {
      sellZone.classList.toggle("hidden", state.activeTab === "sell" || state.activeTab === "admin");
    }

    const root = document.getElementById("appRoot");
    root.textContent = "";

    if (state.activeTab === "marketplace") renderMarketplace(root);
    else if (state.activeTab === "sell") renderSellFlow(root);
    else if (state.activeTab === "help") renderHelp(root);
    else if (state.activeTab === "admin") renderAdmin(root);
  }

  function renderSocietySelector(root) {
    const q = state.filters.societyQuery.trim().toLowerCase();
    const filteredSocieties = state.societies.filter((s) =>
      !q ||
      (s.name || "").toLowerCase().includes(q) ||
      (s.city || "").toLowerCase().includes(q) ||
      (s.approvalAuthority || "").toLowerCase().includes(q)
    );

    const searchInput = el("input", {
      className: "search-input",
      type: "search",
      placeholder: "Search housing society by name, city, or authority (LDA, DHA, TMA)...",
      value: state.filters.societyQuery,
      onInput: (e) => {
        state.filters.societyQuery = e.target.value;
        renderMarketplace(document.getElementById("appRoot"));
        const restored = document.querySelector(".search-input");
        if (restored) {
          restored.focus();
          restored.setSelectionRange(restored.value.length, restored.value.length);
        }
      }
    });

    const grid = el("div", { className: "society-grid" }, filteredSocieties.map((soc) => {
      const liveCount = state.approvedProperties.filter((p) => p.societyId === soc.id).length;
      const isSelected = state.filters.societyId === soc.id;
      const card = el("div", {
        className: "society-card" + (isSelected ? " selected" : "") + (soc.comingSoon ? " locked" : ""),
        onClick: () => {
          if (soc.comingSoon) return;
          state.filters.societyId = isSelected ? "" : soc.id;
          state.filters.blockName = "";
          state.filters.sizeLabel = "";
          render();
        }
      }, [
        el("div", { className: "society-card-top" }, [
          el("div", null, [
            el("div", { className: "society-name", textContent: soc.name }),
            el("div", {
              className: "section-sub",
              textContent: `${soc.city} • ${(soc.developedBlocks || []).length} Dev / ${(soc.underDevelopedBlocks || []).length} Under-Dev`
            })
          ]),
          el("span", {
            className: "badge " + (soc.comingSoon ? "badge-soon" : "badge-live"),
            textContent: soc.comingSoon ? "COMING SOON" : `${liveCount} LIVE`
          })
        ]),
        soc.agentName ? el("div", { className: "agent-strip" }, [
          el("span", { className: "agent-name", textContent: `${soc.agentName} • ${soc.agentDesignation || "Society Desk"}` }),
          el("a", {
            className: "agent-phone",
            href: "tel:" + (soc.agentPhone || "+923008006322"),
            textContent: soc.agentPhone || "+923008006322",
            onClick: (e) => e.stopPropagation()
          })
        ]) : null,
        el("div", { className: "pills-row" }, [
          el("span", { className: "cred-pill primary", textContent: soc.approvalAuthority || "Approved" }),
          soc.nocNumber ? el("span", { className: "cred-pill", textContent: "NOC: " + soc.nocNumber }) : null,
          soc.helpline ? el("span", { className: "cred-pill", textContent: "Helpline: " + soc.helpline }) : null
        ])
      ]);
      return card;
    }));

    const clearBtn = state.filters.societyId
      ? el("button", {
          className: "btn-secondary",
          type: "button",
          textContent: "Show All Societies",
          onClick: () => {
            state.filters.societyId = "";
            state.filters.blockName = "";
            render();
          }
        })
      : null;

    root.appendChild(
      el("section", { className: "society-section" }, [
        el("div", { className: "section-header-row" }, [
          el("div", null, [
            el("h2", { className: "section-title", textContent: "SELECT HOUSING SOCIETY" }),
            el("div", { className: "section-sub", textContent: "Verified NOCs • Registry Offices • Assigned Society Desk Agents" })
          ]),
          clearBtn
        ]),
        searchInput,
        grid
      ])
    );
  }

  function renderMarketplace(root) {
    root.textContent = "";
    renderSocietySelector(root);

    const selectedSoc = state.societies.find((s) => s.id === state.filters.societyId);
    if (selectedSoc) {
      root.appendChild(
        el("section", { className: "panel-card" }, [
          el("div", { className: "section-header-row" }, [
            el("div", null, [
              el("h3", { className: "section-title", textContent: selectedSoc.name }),
              el("div", { className: "section-sub", textContent: selectedSoc.description || "" })
            ])
          ]),
          el("div", { className: "pills-row" }, [
            el("span", { className: "cred-pill primary", textContent: selectedSoc.approvalAuthority }),
            selectedSoc.nocNumber ? el("span", { className: "cred-pill", textContent: "NOC: " + selectedSoc.nocNumber }) : null,
            selectedSoc.registryOffice ? el("span", { className: "cred-pill", textContent: "Transfer: " + selectedSoc.registryOffice }) : null,
            selectedSoc.helpline ? el("span", { className: "cred-pill", textContent: "Helpline: " + selectedSoc.helpline }) : null
          ])
        ])
      );
    }

    // Filters
    const f = state.filters;
    const makeSelect = (options, value, placeholder, onChange) => {
      const sel = el("select", { className: "form-select", onChange: (e) => onChange(e.target.value) });
      sel.appendChild(el("option", { value: "", textContent: placeholder }));
      options.forEach((opt) => {
        const val = typeof opt === "string" ? opt : opt.v;
        const lbl = typeof opt === "string" ? opt : opt.l;
        const o = el("option", { value: val, textContent: lbl });
        if (val === value) o.selected = true;
        sel.appendChild(o);
      });
      return sel;
    };

    const blocks = selectedSoc
      ? (f.blockTier === "DEVELOPED"
          ? selectedSoc.developedBlocks
          : f.blockTier === "UNDER_DEVELOPED"
            ? selectedSoc.underDevelopedBlocks
            : [...(selectedSoc.developedBlocks || []), ...(selectedSoc.underDevelopedBlocks || [])])
      : [];

    const types = f.purpose === "RENT" ? ["HOUSE", "SHOP", "PLAZA"] : ["PLOT", "HOUSE", "SHOP", "PLAZA"];

    root.appendChild(
      el("div", { className: "filters-bar" }, [
        makeSelect(["SELL", "RENT"], f.purpose, "All Purposes", (v) => {
          f.purpose = v;
          if (v === "RENT" && f.propertyType === "PLOT") f.propertyType = "";
          render();
        }),
        makeSelect(
          [{ v: "DEVELOPED", l: "Developed" }, { v: "UNDER_DEVELOPED", l: "Under-Developed" }],
          f.blockTier,
          "All Tiers",
          (v) => { f.blockTier = v; f.blockName = ""; render(); }
        ),
        makeSelect(blocks || [], f.blockName, "All Blocks", (v) => { f.blockName = v; render(); }),
        makeSelect(["RESIDENTIAL", "COMMERCIAL"], f.zone, "All Zones", (v) => { f.zone = v; render(); }),
        makeSelect(types, f.propertyType, "All Types", (v) => { f.propertyType = v; render(); }),
        makeSelect(["3 Marla", "3.5 Marla", "5 Marla", "7 Marla", "10 Marla", "1 Kanal", "4 Marla", "8 Marla"], f.sizeLabel, "All Sizes", (v) => { f.sizeLabel = v; render(); }),
        makeSelect(
          [{ v: "LATEST", l: "Sort: Latest" }, { v: "LOW", l: "Price: Low-High" }, { v: "HIGH", l: "Price: High-Low" }],
          f.sort,
          "Sort",
          (v) => { f.sort = v || "LATEST"; render(); }
        )
      ])
    );

    let items = state.approvedProperties.filter((p) => {
      if (f.societyId && p.societyId !== f.societyId) return false;
      if (f.purpose && p.purpose !== f.purpose) return false;
      if (f.blockTier && p.blockTier !== f.blockTier) return false;
      if (f.blockName && p.blockName !== f.blockName) return false;
      if (f.zone && p.zone !== f.zone) return false;
      if (f.propertyType && p.propertyType !== f.propertyType) return false;
      if (f.sizeLabel && p.sizeLabel !== f.sizeLabel) return false;
      return true;
    });

    if (f.sort === "LOW") items = [...items].sort((a, b) => (a.pricePkr || 0) - (b.pricePkr || 0));
    if (f.sort === "HIGH") items = [...items].sort((a, b) => (b.pricePkr || 0) - (a.pricePkr || 0));

    root.appendChild(
      el("div", { className: "section-header-row" }, [
        el("h3", { className: "section-title", textContent: `Verified Listings (${items.length})` }),
        el("span", { className: "cred-pill primary", textContent: "100% Agency Escrow • Seller Phone Hidden" })
      ])
    );

    if (items.length === 0) {
      root.appendChild(el("div", { className: "panel-card", textContent: "No matching approved listings. Try clearing a filter above." }));
      return;
    }

    const grid = el("div", { className: "listings-grid" }, items.map((p) => {
      const installmentBox = p.blockTier === "UNDER_DEVELOPED" && (p.landCostPkr > 0 || p.totalBookingPricePkr > 0)
        ? el("div", { className: "installment-box" }, [
            el("span", null, "Land: " + formatPkr(p.landCostPkr)),
            el("span", null, "Dev: " + formatPkr(p.developmentChargesPkr)),
            el("strong", null, "Booking: " + formatPkr(p.totalBookingPricePkr)),
            el("strong", null, "Paid: " + formatPkr(p.paidAmountPkr))
          ])
        : null;

      return el("article", { className: "listing-card" }, [
        el("div", { className: "listing-photo-box" }, [
          el("img", { className: "listing-photo", src: getSampleImage(p), alt: p.sizeLabel + " " + p.propertyType }),
          el("span", { className: "photo-badge-left", textContent: `${p.sizeLabel} ${p.propertyType}` }),
          el("span", { className: "photo-badge-right", textContent: p.purpose === "RENT" ? "FOR RENT" : "FOR SALE" })
        ]),
        el("div", { className: "listing-body" }, [
          el("div", { className: "price-row" }, [
            el("span", { className: "price-pkr", textContent: formatPkr(p.pricePkr) }),
            el("span", { className: "cred-pill", textContent: p.blockTier === "UNDER_DEVELOPED" ? "Under-Developed" : "Developed" })
          ]),
          el("strong", { textContent: `${p.societyName} • ${p.blockName}${p.plotNumber ? " • " + p.plotNumber : ""}` }),
          p.description ? el("p", { style: "margin:0;font-size:12px;color:#445D4B;", textContent: p.description }) : null,
          installmentBox,
          el("div", { className: "card-actions" }, [
            p.mapsUrl ? el("a", { className: "btn-secondary", href: p.mapsUrl, target: "_blank", rel: "noopener", textContent: "Map Pin" }) : null,
            el("button", {
              className: "btn-primary",
              type: "button",
              textContent: "Contact Agency",
              onClick: () => openLeadModal(p)
            })
          ])
        ])
      ]);
    }));

    root.appendChild(grid);
  }

  function openLeadModal(prop) {
    const nameIn = el("input", { className: "form-input", placeholder: "Your Full Name", value: state.userName || "" });
    const phoneIn = el("input", { className: "form-input", placeholder: "Pakistani Mobile (03XX / +923XX)" });
    const msgIn = el("textarea", {
      className: "form-textarea",
      rows: 3,
      textContent: `Interested in ${prop.sizeLabel} ${prop.propertyType} in ${prop.societyName} (${prop.blockName}). Please arrange Escrow viewing.`
    });

    openModal(
      el("div", { className: "modal-box" }, [
        el("h3", { className: "section-title", textContent: "Contact Green Properties Escrow" }),
        el("div", { className: "cred-pill", textContent: "100% Privacy: Seller identity stays hidden. Lead routes to Agency Escrow CRM." }),
        el("strong", { textContent: `${prop.sizeLabel} ${prop.propertyType} • ${formatPkr(prop.pricePkr)}` }),
        nameIn,
        phoneIn,
        msgIn,
        el("div", { className: "card-actions" }, [
          el("button", { className: "btn-secondary", type: "button", textContent: "Cancel", onClick: closeModal }),
          el("button", {
            className: "btn-primary",
            type: "button",
            textContent: "Submit Escrow Lead",
            onClick: () => {
              if (!nameIn.value.trim() || !phoneIn.value.trim()) {
                showToast("Enter your name and phone number.");
                return;
              }
              if (hasBridge()) {
                window.GreenPropsBridge.submitLead(prop.id, nameIn.value.trim(), phoneIn.value.trim(), msgIn.value.trim());
                closeModal();
                showToast("Escrow inquiry sent to Green Properties CRM!");
              } else if (fb && fb.auth.currentUser) {
                const { fsMod, db, auth } = fb;
                fsMod.addDoc(fsMod.collection(db, "leads"), {
                  buyerId: auth.currentUser.uid,
                  buyerName: nameIn.value.trim().slice(0, 80),
                  buyerPhone: phoneIn.value.trim().slice(0, 25),
                  buyerEmail: auth.currentUser.email || "",
                  propertyId: prop.id,
                  propertySummary: `${prop.sizeLabel} ${prop.propertyType} • ${formatPkr(prop.pricePkr)}`.slice(0, 200),
                  societyName: (prop.societyName || "").slice(0, 120),
                  message: msgIn.value.trim().slice(0, 500),
                  status: "NEW",
                  adminNotes: "",
                  createdAt: fsMod.serverTimestamp(),
                  updatedAt: fsMod.serverTimestamp()
                }).then(() => {
                  closeModal();
                  showToast("Escrow inquiry sent to Green Properties CRM!");
                }).catch(() => showToast("Could not send lead. Ensure Google Sign-In is active."));
              } else {
                closeModal();
                showToast("Please click Google Sign-In in the header to submit live Escrow leads.");
              }
            }
          })
        ])
      ])
    );
  }

  function renderSellFlow(root) {
    const activeSocieties = state.societies.filter((s) => !s.comingSoon);
    let soc = activeSocieties[0] || state.societies[0];
    if (!soc) {
      root.appendChild(el("div", { className: "panel-card", textContent: "No active societies loaded." }));
      return;
    }

    const card = el("div", { className: "panel-card" });
    card.appendChild(el("h2", { className: "section-title", textContent: "Sell or Rent Property via Escrow" }));
    card.appendChild(el("div", { className: "section-sub", textContent: "All submissions enter PENDING Admin Audit. Seller phone is encrypted/hidden from public." }));

    const socSel = el("select", { className: "form-select" });
    activeSocieties.forEach((s) => socSel.appendChild(el("option", { value: s.id, textContent: `${s.name} (${s.city})` })));

    const purposeSel = el("select", { className: "form-select" }, [
      el("option", { value: "SELL", textContent: "SELL" }),
      el("option", { value: "RENT", textContent: "RENT" })
    ]);
    const tierSel = el("select", { className: "form-select" }, [
      el("option", { value: "DEVELOPED", textContent: "Developed" }),
      el("option", { value: "UNDER_DEVELOPED", textContent: "Under-Developed" })
    ]);
    const blockSel = el("select", { className: "form-select" });
    const zoneSel = el("select", { className: "form-select" }, [
      el("option", { value: "RESIDENTIAL", textContent: "RESIDENTIAL" }),
      el("option", { value: "COMMERCIAL", textContent: "COMMERCIAL" })
    ]);
    const typeSel = el("select", { className: "form-select" });
    const sizeSel = el("select", { className: "form-select" });

    const plotIn = el("input", { className: "form-input", placeholder: "Plot / House / Shop Number" });
    const priceIn = el("input", { className: "form-input", type: "number", placeholder: "Demand Price (PKR)" });
    const landIn = el("input", { className: "form-input", type: "number", placeholder: "Land Cost (PKR)" });
    const devIn = el("input", { className: "form-input", type: "number", placeholder: "Development Charges (PKR)" });
    const paidIn = el("input", { className: "form-input", type: "number", placeholder: "Paid Amount (PKR)" });
    const mapsIn = el("input", { className: "form-input", placeholder: "Google Maps Pin URL", value: "https://maps.google.com/?q=31.6088,74.2254" });
    const descIn = el("textarea", { className: "form-textarea", rows: 2, placeholder: "Highlights & features..." });
    const sellerNameIn = el("input", { className: "form-input", placeholder: "Private Seller Name", value: state.userName || "" });
    const sellerPhoneIn = el("input", { className: "form-input", placeholder: "Private Seller Phone (+92 / 03XX)" });
    const installmentWrap = el("div", { className: "form-grid hidden" }, [landIn, devIn, paidIn]);

    function syncSchema() {
      soc = activeSocieties.find((s) => s.id === socSel.value) || activeSocieties[0];
      const blocks = tierSel.value === "DEVELOPED" ? (soc.developedBlocks || []) : (soc.underDevelopedBlocks || []);
      blockSel.textContent = "";
      blocks.forEach((b) => blockSel.appendChild(el("option", { value: b, textContent: b })));

      const types = (zoneSel.value === "RESIDENTIAL" ? (soc.residentialTypes || ["PLOT", "HOUSE"]) : (soc.commercialTypes || ["PLOT", "SHOP", "PLAZA"]))
        .filter((t) => !(purposeSel.value === "RENT" && t === "PLOT"));
      typeSel.textContent = "";
      types.forEach((t) => typeSel.appendChild(el("option", { value: t, textContent: t })));

      const sizes = zoneSel.value === "RESIDENTIAL" ? (soc.residentialSizes || ["5 Marla"]) : (soc.commercialSizes || ["4 Marla"]);
      sizeSel.textContent = "";
      sizes.forEach((sz) => sizeSel.appendChild(el("option", { value: sz, textContent: sz })));

      installmentWrap.classList.toggle("hidden", tierSel.value !== "UNDER_DEVELOPED");
    }

    [socSel, purposeSel, tierSel, zoneSel].forEach((s) => s.addEventListener("change", syncSchema));
    syncSchema();

    card.appendChild(el("div", { className: "form-grid" }, [socSel, purposeSel, tierSel, blockSel, zoneSel, typeSel, sizeSel, plotIn, priceIn, mapsIn, sellerNameIn, sellerPhoneIn]));
    card.appendChild(installmentWrap);
    card.appendChild(descIn);
    card.appendChild(
      el("button", {
        className: "btn-primary",
        type: "button",
        textContent: "Submit for Admin Audit (PENDING)",
        onClick: () => {
          const price = Number(priceIn.value || 0);
          if (price <= 0 || !sellerNameIn.value.trim() || !sellerPhoneIn.value.trim()) {
            showToast("Enter valid price, seller name, and +92 phone.");
            return;
          }
          const payload = {
            societyId: soc.id,
            societyName: soc.name,
            purpose: purposeSel.value,
            blockTier: tierSel.value,
            blockName: blockSel.value,
            zone: zoneSel.value,
            propertyType: typeSel.value,
            sizeLabel: sizeSel.value,
            plotNumber: plotIn.value.trim(),
            pricePkr: price,
            landCostPkr: Number(landIn.value || 0),
            developmentChargesPkr: Number(devIn.value || 0),
            paidAmountPkr: Number(paidIn.value || 0),
            mapsUrl: mapsIn.value.trim(),
            description: descIn.value.trim(),
            sellerName: sellerNameIn.value.trim(),
            sellerPhone: sellerPhoneIn.value.trim()
          };
          if (hasBridge()) {
            window.GreenPropsBridge.submitProperty(JSON.stringify(payload));
            showToast("Property submitted to Admin Audit Queue!");
            state.activeTab = "marketplace";
            render();
          } else if (fb && fb.auth.currentUser) {
            const { fsMod, db, auth } = fb;
            const uid = auth.currentUser.uid;
            const propRef = fsMod.doc(fsMod.collection(db, "properties"));
            const propDoc = {
              ownerId: uid,
              societyId: payload.societyId,
              societyName: payload.societyName,
              purpose: payload.purpose,
              blockTier: payload.blockTier,
              blockName: payload.blockName,
              zone: payload.zone,
              propertyType: payload.propertyType,
              sizeLabel: payload.sizeLabel,
              plotNumber: payload.plotNumber,
              pricePkr: Math.round(payload.pricePkr),
              landCostPkr: Math.round(payload.landCostPkr),
              developmentChargesPkr: Math.round(payload.developmentChargesPkr),
              totalBookingPricePkr: Math.round(payload.landCostPkr + payload.developmentChargesPkr),
              paidAmountPkr: Math.round(payload.paidAmountPkr),
              mapsUrl: payload.mapsUrl,
              description: payload.description,
              mediaCount: 0,
              approvalStatus: "PENDING",
              disapprovalTags: [],
              disapprovalReason: "",
              createdAt: fsMod.serverTimestamp(),
              updatedAt: fsMod.serverTimestamp()
            };
            Promise.all([
              fsMod.setDoc(propRef, propDoc),
              fsMod.setDoc(fsMod.doc(db, "properties", propRef.id, "privateContact", "seller"), {
                ownerId: uid,
                sellerName: payload.sellerName,
                sellerPhone: payload.sellerPhone,
                sellerEmail: auth.currentUser.email || "",
                createdAt: fsMod.serverTimestamp(),
                updatedAt: fsMod.serverTimestamp()
              })
            ]).then(() => {
              showToast("Property submitted to Admin Audit Queue!");
              state.activeTab = "marketplace";
              render();
            }).catch(() => showToast("Submission failed. Check required fields."));
          } else {
            showToast("Please click Google Sign-In in the header to submit a property.");
          }
        }
      })
    );
    root.appendChild(card);
  }

  function renderHelp(root) {
    root.appendChild(
      el("div", { className: "panel-card" }, [
        el("h2", { className: "section-title", textContent: "Green Properties Agency Escrow Desk" }),
        el("p", { style: "margin:0;font-size:13px;", textContent: "Official Domain: greenproperties.pk • Email: greenproperties800@gmail.com • Official Helpline: +923008006322" }),
        el("div", { className: "pills-row" }, [
          el("a", { className: "btn-secondary", href: "tel:+923008006322", textContent: "Call +923008006322" }),
          el("a", { className: "btn-secondary", href: "https://wa.me/923008006322", target: "_blank", rel: "noopener", textContent: "WhatsApp Escrow Desk" })
        ])
      ])
    );
  }

  function openAdminGateModal() {
    if (!state.isAdminAccount) {
      openModal(
        el("div", { className: "modal-box" }, [
          el("h3", { className: "section-title", textContent: "Strict Admin Security Gate" }),
          el("p", {
            style: "margin:0;color:#B71C1C;font-size:13px;font-weight:600;",
            textContent: `Access Denied: Signed in as ${state.userEmail}. Admin Panel is strictly locked to ${ADMIN_EMAIL}.`
          }),
          el("button", { className: "btn-secondary", type: "button", textContent: "Close", onClick: closeModal })
        ])
      );
      return;
    }

    const pinIn = el("input", { className: "form-input", type: "password", placeholder: "Enter Admin Security PIN (Default: 800632)" });
    const phoneIn = el("input", { className: "form-input hidden", placeholder: "Official Recovery Phone (+923008006322)" });
    const newPinIn = el("input", { className: "form-input hidden", type: "password", placeholder: "New Admin PIN" });
    let resetMode = false;

    const toggleBtn = el("button", {
      className: "btn-secondary",
      type: "button",
      textContent: "Forgot Password? Verify +923008006322",
      onClick: () => {
        resetMode = !resetMode;
        pinIn.classList.toggle("hidden", resetMode);
        phoneIn.classList.toggle("hidden", !resetMode);
        newPinIn.classList.toggle("hidden", !resetMode);
        toggleBtn.textContent = resetMode ? "Back to PIN Login" : "Forgot Password? Verify +923008006322";
      }
    });

    openModal(
      el("div", { className: "modal-box" }, [
        el("h3", { className: "section-title", textContent: "Admin Gate • greenproperties800@gmail.com" }),
        pinIn,
        phoneIn,
        newPinIn,
        toggleBtn,
        el("div", { className: "card-actions" }, [
          el("button", { className: "btn-secondary", type: "button", textContent: "Cancel", onClick: closeModal }),
          el("button", {
            className: "btn-primary",
            type: "button",
            textContent: "Unlock Admin",
            onClick: () => {
              if (!resetMode) {
                if (hasBridge()) {
                  const ok = window.GreenPropsBridge.verifyAdminPin(pinIn.value.trim());
                  if (ok) {
                    state.adminUnlocked = true;
                    state.activeTab = "admin";
                    closeModal();
                    render();
                  } else {
                    showToast("Incorrect Admin PIN.");
                  }
                } else if (pinIn.value.trim() === DEFAULT_ADMIN_PIN) {
                  state.adminUnlocked = true;
                  state.activeTab = "admin";
                  closeModal();
                  render();
                } else {
                  showToast("Incorrect Admin PIN.");
                }
              } else {
                const digits = phoneIn.value.replace(/\s+/g, "");
                if (!RECOVERY_PHONES.includes(digits)) {
                  showToast("Rejected: Only +923008006322 / 03008006322 allowed.");
                  return;
                }
                if (hasBridge()) {
                  window.GreenPropsBridge.resetAdminPin(digits, newPinIn.value.trim());
                }
                showToast("Admin PIN verified!");
                closeModal();
              }
            }
          })
        ])
      ])
    );
  }

  function renderAdmin(root) {
    const pending = state.allProperties.filter((p) => p.approvalStatus === "PENDING");
    const approved = state.allProperties.filter((p) => p.approvalStatus === "APPROVED");
    const disapproved = state.allProperties.filter((p) => p.approvalStatus === "DISAPPROVED");

    const nav = el("div", { className: "pills-row" }, [
      ["overview", "Overview"],
      ["queue", `Audit Queue (${pending.length})`],
      ["leads", `Escrow CRM (${state.leads.length})`],
      ["societies", `Societies (${state.societies.length})`]
    ].map(([k, lbl]) => el("button", {
      className: state.adminSection === k ? "btn-primary" : "btn-secondary",
      type: "button",
      style: "flex:0 0 auto;",
      textContent: lbl,
      onClick: () => { state.adminSection = k; render(); }
    })));

    root.appendChild(nav);

    if (state.adminSection === "overview") {
      root.appendChild(
        el("div", { className: "kpi-grid" }, [
          el("div", { className: "kpi-card" }, [el("div", { className: "kpi-val", textContent: String(pending.length) }), el("div", { className: "kpi-lbl", textContent: "Pending Audits" })]),
          el("div", { className: "kpi-card" }, [el("div", { className: "kpi-val", textContent: String(approved.length) }), el("div", { className: "kpi-lbl", textContent: "Approved Live" })]),
          el("div", { className: "kpi-card" }, [el("div", { className: "kpi-val", textContent: String(disapproved.length) }), el("div", { className: "kpi-lbl", textContent: "Disapproved" })]),
          el("div", { className: "kpi-card" }, [el("div", { className: "kpi-val", textContent: String(state.leads.length) }), el("div", { className: "kpi-lbl", textContent: "Escrow Leads" })])
        ])
      );
    } else if (state.adminSection === "queue") {
      state.allProperties.forEach((p) => {
        root.appendChild(
          el("div", { className: "panel-card" }, [
            el("div", { className: "section-header-row" }, [
              el("strong", { textContent: `${p.sizeLabel} ${p.propertyType} • ${p.societyName} (${p.blockName})` }),
              el("span", {
                className: "badge " + (p.approvalStatus === "APPROVED" ? "badge-live" : p.approvalStatus === "PENDING" ? "badge-pending" : "badge-disapproved"),
                textContent: p.approvalStatus
              })
            ]),
            el("div", { textContent: `${formatPkr(p.pricePkr)} • Plot: ${p.plotNumber || "N/A"}` }),
            el("div", { className: "pills-row" }, [
              el("button", {
                className: "btn-primary",
                type: "button",
                textContent: "Approve Live",
                onClick: () => {
                  if (hasBridge()) window.GreenPropsBridge.approveProperty(p.id);
                  else if (fb) fb.fsMod.updateDoc(fb.fsMod.doc(fb.db, "properties", p.id), { approvalStatus: "APPROVED", disapprovalTags: [], disapprovalReason: "", updatedAt: fb.fsMod.serverTimestamp() });
                  showToast("Approved Live!");
                }
              }),
              el("button", {
                className: "btn-danger",
                type: "button",
                textContent: "Disapprove",
                onClick: () => {
                  if (hasBridge()) window.GreenPropsBridge.disapproveProperty(p.id, "UNCLEAR_MEDIA", "Flagged from Web Admin");
                  else if (fb) fb.fsMod.updateDoc(fb.fsMod.doc(fb.db, "properties", p.id), { approvalStatus: "DISAPPROVED", disapprovalTags: ["UNCLEAR_MEDIA"], disapprovalReason: "Flagged from Web Admin", updatedAt: fb.fsMod.serverTimestamp() });
                  showToast("Marked Disapproved.");
                }
              })
            ])
          ])
        );
      });
    } else if (state.adminSection === "leads") {
      state.leads.forEach((l) => {
        root.appendChild(
          el("div", { className: "panel-card" }, [
            el("strong", { textContent: `${l.buyerName} (${l.buyerPhone}) • ${l.status}` }),
            el("div", { textContent: `${l.societyName} — ${l.propertySummary}` }),
            el("div", { className: "pills-row" }, ["NEW", "CONTACTED", "VIEWING_SCHEDULED", "DEAL_IN_PROGRESS", "CLOSED"].map((st) =>
              el("button", {
                className: l.status === st ? "btn-primary" : "btn-secondary",
                type: "button",
                style: "flex:0 0 auto;",
                textContent: st,
                onClick: () => {
                  if (hasBridge()) window.GreenPropsBridge.updateLeadStatus(l.id, st);
                  else if (fb) fb.fsMod.updateDoc(fb.fsMod.doc(fb.db, "leads", l.id), { status: st, updatedAt: fb.fsMod.serverTimestamp() });
                  showToast("Lead -> " + st);
                }
              })
            ))
          ])
        );
      });
    } else {
      state.societies.forEach((s) => {
        root.appendChild(
          el("div", { className: "panel-card" }, [
            el("strong", { textContent: `${s.name} (${s.city}) • ${s.approvalAuthority}` }),
            el("div", { textContent: `NOC: ${s.nocNumber} • Agent: ${s.agentName} (${s.agentPhone})` })
          ])
        );
      });
    }
  }

  document.addEventListener("DOMContentLoaded", () => {
    document.querySelectorAll(".nav-tab").forEach((btn) => {
      btn.addEventListener("click", () => {
        state.activeTab = btn.getAttribute("data-tab");
        render();
      });
    });

    document.getElementById("bottomSellCta").addEventListener("click", () => {
      state.activeTab = "sell";
      render();
    });

    document.getElementById("adminGateBtn").addEventListener("click", () => {
      if (state.adminUnlocked && state.isAdminAccount) {
        state.activeTab = "admin";
        render();
      } else {
        openAdminGateModal();
      }
    });

    const installBtn = document.getElementById("installPwaBtn");
    if (installBtn) {
      installBtn.addEventListener("click", async () => {
        if (deferredInstallPrompt) {
          deferredInstallPrompt.prompt();
          await deferredInstallPrompt.userChoice;
          deferredInstallPrompt = null;
          installBtn.classList.add("hidden");
        }
      });
    }

    if (hasBridge()) {
      try {
        window.updateGreenPropsState(window.GreenPropsBridge.getInitialStateJson());
      } catch (_) {}
    } else {
      state.societies = DEFAULT_SEED.societies;
      state.approvedProperties = DEFAULT_SEED.approvedProperties;
      render();
      initStandaloneFirebase();
    }
  });
})();
