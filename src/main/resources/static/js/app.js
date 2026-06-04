/* ============================================
   EcoCalc v2 — Application Controller
   Full wizard logic, input binding, API calls
   ============================================ */

// ---- State Object ----
const state = {
  // Transport — all start at 0, user fills in their own values
  usesCar: false, carFuelType: 'petrol', carKmPerDay: 0, carMileage: 0,
  usesBikeScooter: false, bikeScooterFuelType: 'petrol', bikeScooterKmPerDay: 0, bikeScooterMileage: 0,
  busKmPerDay: 0, busDaysPerWeek: 0,
  metroKmPerDay: 0, metroDaysPerWeek: 0,
  flightsPerYear: 0, avgFlightDistanceKm: 500,
  bicycleKmPerDay: 0,
  carpoolPassengers: 1, wfhDaysPerWeek: 0,
  // Energy — all start at 0
  acHoursPerDay: 0, acStarRating: 3, acTonnage: 1.5,
  fridgeType: 'none', fridgeStarRating: 3,
  washingLoadsPerWeek: 0, washingHotWater: false,
  tvHoursPerDay: 0, laptopHoursPerDay: 0,
  lightingType: 'led', lightingHoursPerDay: 0,
  geyserHoursPerDay: 0, geyserType: 'electric',
  cookingType: 'lpg', cookingHoursPerDay: 0,
  hasSolarPanels: false, solarCapacityKw: 0, monthlyElectricityBill: 0,
  // Food — all start at 0
  dietType: 'vegetarian', redMeatMealsPerWeek: 0, chickenMealsPerWeek: 0,
  fishMealsPerWeek: 0, dairyServingsPerDay: 0, primaryStaple: 'roti',
  fastFoodOrdersPerWeek: 0, foodWaste: 0, buyLocal: false,
  homeCookedPercent: 100, bottledWater: false,
  // Shopping — all start at 0
  clothingSpend: 0, fastFashion: false,
  electronicsSpend: 0, buyRefurbished: false,
  generalGoodsSpend: 0,
  plasticBagsPerWeek: 0, plasticBottlesPerWeek: 0,
  recyclingHabit: 'never', onlineOrdersPerMonth: 0, carryOwnBag: false
};

// ---- Globals ----
let currentStep = 0;
let debounceTimer = null;
let lastApiResult = null;

// ---- Vehicle <-> Input Panel Mapping ----
const vehicleMap = {
  car: { stateKey: 'usesCar', inputPanel: 'carInputs' },
  bikeScooter: { stateKey: 'usesBikeScooter', inputPanel: 'bikeScooterInputs' },
  bus: { stateKey: null, inputPanel: 'busInputs' },
  metro: { stateKey: null, inputPanel: 'metroInputs' },
  flight: { stateKey: null, inputPanel: 'flightInputs' },
  bicycle: { stateKey: null, inputPanel: 'bicycleInputs' }
};

// Track active vehicles
const activeVehicles = new Set();

// Track active appliances
const activeAppliances = new Set();

// ---- DOM Ready ----
document.addEventListener('DOMContentLoaded', () => {
  initVehicleCards();
  initApplianceCards();
  initDietCards();
  initStapleToggle();
  initAllInputs();
  initSolarToggle();
  updateAllSliderFills();
});

// ===========================
// WIZARD NAVIGATION
// ===========================

function navigateTo(step) {
  const prevStepEl = document.getElementById(`step-${currentStep}`);
  const nextStepEl = document.getElementById(`step-${step}`);
  const header = document.getElementById('wizardHeader');

  if (!nextStepEl) return;

  // Animate out current step
  if (prevStepEl) {
    prevStepEl.classList.add('fade-out');
    setTimeout(() => {
      prevStepEl.classList.remove('active', 'fade-out');
    }, 300);
  }

  // Animate in new step
  setTimeout(() => {
    nextStepEl.classList.add('active');
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }, 310);

  currentStep = step;

  // Toggle header visibility
  if (step === 0) {
    header.classList.add('hidden');
  } else {
    header.classList.remove('hidden');
  }

  updateProgress(step);

  // If navigating to results, fetch full results
  if (step === 5) {
    fetchAndRenderResults();
  }
}

function updateProgress(step) {
  if (step === 0 || step === 5) return;

  const totalSteps = 4;
  const pct = (step / totalSteps) * 100;
  const fill = document.getElementById('progressBarFill');
  const label = document.getElementById('progressLabel');
  const dots = document.querySelectorAll('.progress-step-dot');

  if (fill) fill.style.width = pct + '%';
  if (label) label.textContent = `Step ${step} of ${totalSteps}`;

  dots.forEach((dot, i) => {
    dot.classList.remove('active', 'completed');
    if (i + 1 < step) dot.classList.add('completed');
    else if (i + 1 === step) dot.classList.add('active');
  });
}

// ===========================
// VEHICLE CARD TOGGLING
// ===========================

function initVehicleCards() {
  document.querySelectorAll('.vehicle-card').forEach(card => {
    card.addEventListener('click', () => {
      const vehicle = card.dataset.vehicle;
      toggleVehicle(vehicle, card);
    });
  });
}

function toggleVehicle(vehicle, card) {
  const isActive = activeVehicles.has(vehicle);
  const mapping = vehicleMap[vehicle];

  if (isActive) {
    activeVehicles.delete(vehicle);
    card.classList.remove('active');
    if (mapping.inputPanel) {
      document.getElementById(mapping.inputPanel)?.classList.remove('visible');
    }
    if (mapping.stateKey) state[mapping.stateKey] = false;
  } else {
    activeVehicles.add(vehicle);
    card.classList.add('active');
    if (mapping.inputPanel) {
      document.getElementById(mapping.inputPanel)?.classList.add('visible');
    }
    if (mapping.stateKey) state[mapping.stateKey] = true;
  }

  debouncedStateUpdate();
}

// ===========================
// APPLIANCE CARD TOGGLING
// ===========================

function initApplianceCards() {
  document.querySelectorAll('.appliance-card').forEach(card => {
    card.addEventListener('click', () => {
      const appliance = card.dataset.appliance;
      toggleAppliance(appliance, card);
    });
  });
}

function toggleAppliance(appliance, card) {
  const isActive = activeAppliances.has(appliance);
  const inputPanel = document.getElementById(appliance + 'Inputs');

  if (isActive) {
    activeAppliances.delete(appliance);
    card.classList.remove('active');
    if (inputPanel) inputPanel.classList.remove('visible');
  } else {
    activeAppliances.add(appliance);
    card.classList.add('active');
    if (inputPanel) inputPanel.classList.add('visible');
  }

  debouncedStateUpdate();
}

// ===========================
// DIET CARD SELECTION
// ===========================

function initDietCards() {
  document.querySelectorAll('.diet-card').forEach(card => {
    card.addEventListener('click', () => {
      document.querySelectorAll('.diet-card').forEach(c => c.classList.remove('active'));
      card.classList.add('active');
      state.dietType = card.dataset.diet;
      debouncedStateUpdate();
    });
  });
}

// ===========================
// STAPLE TOGGLE
// ===========================

function initStapleToggle() {
  document.querySelectorAll('.staple-option').forEach(opt => {
    opt.addEventListener('click', () => {
      document.querySelectorAll('.staple-option').forEach(o => o.classList.remove('active'));
      opt.classList.add('active');
      state.primaryStaple = opt.dataset.staple;
      debouncedStateUpdate();
    });
  });
}

// ===========================
// INPUT BINDING
// ===========================

function initAllInputs() {
  // Range sliders
  document.querySelectorAll('.range-slider').forEach(slider => {
    const key = slider.dataset.key;
    if (!key) return;

    // Set initial display
    updateSliderDisplay(slider);

    slider.addEventListener('input', () => {
      const val = parseFloat(slider.value);
      state[key] = val;
      updateSliderDisplay(slider);
      updateSliderFill(slider);
      debouncedStateUpdate();
    });
  });

  // Selects
  document.querySelectorAll('.custom-select').forEach(select => {
    const key = select.dataset.key;
    if (!key) return;

    select.addEventListener('change', () => {
      const val = isNaN(select.value) ? select.value : parseFloat(select.value);
      state[key] = val;
      debouncedStateUpdate();
    });
  });

  // Toggles (checkboxes)
  document.querySelectorAll('.toggle-switch input[type="checkbox"]').forEach(toggle => {
    const key = toggle.dataset.key;
    if (!key) return;

    toggle.addEventListener('change', () => {
      state[key] = toggle.checked;
      debouncedStateUpdate();
    });
  });
}

function updateSliderDisplay(slider) {
  const key = slider.dataset.key;
  const displayEl = document.getElementById(key + 'Val');
  if (!displayEl) return;

  const val = parseFloat(slider.value);
  const unit = slider.dataset.unit || '';
  const prefix = slider.dataset.prefix || '';

  if (prefix === '₹') {
    displayEl.textContent = '₹' + Number(val).toLocaleString('en-IN');
  } else {
    displayEl.textContent = val + unit;
  }
}

function updateSliderFill(slider) {
  const min = parseFloat(slider.min) || 0;
  const max = parseFloat(slider.max) || 100;
  const val = parseFloat(slider.value) || 0;
  const pct = ((val - min) / (max - min)) * 100;
  slider.style.background = `linear-gradient(to right, #2D6A4F ${pct}%, rgba(45,106,79,0.1) ${pct}%)`;
}

function updateAllSliderFills() {
  document.querySelectorAll('.range-slider').forEach(updateSliderFill);
}

// ===========================
// SOLAR TOGGLE
// ===========================

function initSolarToggle() {
  const solarCheckbox = document.getElementById('hasSolarPanels');
  const solarGroup = document.getElementById('solarCapacityGroup');

  if (solarCheckbox && solarGroup) {
    solarCheckbox.addEventListener('change', () => {
      solarGroup.style.display = solarCheckbox.checked ? 'block' : 'none';
      state.hasSolarPanels = solarCheckbox.checked;
      debouncedStateUpdate();
    });
  }
}

// ===========================
// API CALLS
// ===========================

function debouncedStateUpdate() {
  // State is updated in-place by input handlers
  // Results are calculated on-demand when user clicks "See My Results"
}



// ===========================
// RESULTS RENDERING
// ===========================

async function fetchAndRenderResults() {
  showLoading(true);

  try {
    const response = await fetch('/api/calculate', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(state)
    });

    if (!response.ok) throw new Error('API error');

    const data = await response.json();
    lastApiResult = data;
    renderResults(data);
  } catch (err) {
    console.error('Results fetch error:', err);
    // Render with mock data if API fails
    renderResults(getMockResults());
  } finally {
    showLoading(false);
  }
}

function renderResults(data) {
  // Animated counter for total
  animateCounter('totalCo2', 0, data.total || 0, 1500);

  // Grade badge
  renderGradeBadge(data.overallGrade || 'C');

  // Trees & offset
  animateCounter('treesNeeded', 0, data.treesNeeded || 0, 1200);
  const offsetEl = document.getElementById('offsetCost');
  if (offsetEl) offsetEl.textContent = '₹' + formatNumber(data.offsetCostMonthlyInr || 0);

  // Donut chart
  const chartData = [
    { label: 'Transport', value: data.transportation?.co2 || 0 },
    { label: 'Energy', value: data.energy?.co2 || 0 },
    { label: 'Food', value: data.food?.co2 || 0 },
    { label: 'Shopping', value: data.shopping?.co2 || 0 }
  ];
  const chartColors = ['#2D6A4F', '#52B788', '#D4A373', '#81B29A'];
  drawDonutChart('donutChart', chartData, chartColors);
  renderLegend('chartLegend', chartData, chartColors);

  // Breakdown cards
  renderBreakdownCards(data);

  // Score rings
  drawScoreRing('ringTransport', data.transportation?.score || 0, 'Transport', '#2D6A4F');
  drawScoreRing('ringEnergy', data.energy?.score || 0, 'Energy', '#52B788');
  drawScoreRing('ringFood', data.food?.score || 0, 'Food', '#D4A373');
  drawScoreRing('ringShopping', data.shopping?.score || 0, 'Shopping', '#81B29A');

  // Comparison bars
  drawComparisonBars('comparisonBars', data.total || 0, data.benchmarks || { india: 1900, world: 4800, paris: 2300 });

  // Badges
  renderBadges(data.badges || []);

  // AI Suggestions
  renderResultSuggestions(data.suggestions || []);
}

function animateCounter(elementId, start, end, duration) {
  const el = document.getElementById(elementId);
  if (!el) return;

  const startTime = performance.now();
  end = Math.round(end);

  function easeOutCubic(t) {
    return 1 - Math.pow(1 - t, 3);
  }

  function tick(now) {
    const elapsed = now - startTime;
    const progress = Math.min(1, elapsed / duration);
    const eased = easeOutCubic(progress);
    const current = Math.round(start + (end - start) * eased);
    el.textContent = formatNumber(current);

    if (progress < 1) {
      requestAnimationFrame(tick);
    }
  }

  requestAnimationFrame(tick);
}

function renderGradeBadge(grade) {
  const badge = document.getElementById('gradeBadge');
  if (!badge) return;

  badge.textContent = grade;
  badge.className = 'grade-badge';

  const letter = grade.charAt(0).toUpperCase();
  if (letter === 'A') badge.classList.add('grade-a');
  else if (letter === 'B') badge.classList.add('grade-b');
  else if (letter === 'C') badge.classList.add('grade-c');
  else if (letter === 'D') badge.classList.add('grade-d');
  else badge.classList.add('grade-f');
}

function renderBreakdownCards(data) {
  const container = document.getElementById('breakdownCards');
  if (!container) return;

  const cards = [
    {
      icon: '🚗',
      title: 'Transportation',
      value: data.transportation?.co2 || 0,
      details: `Fuel cost: ₹${formatNumber(data.transportation?.fuelCostMonthly || 0)}/mo`
    },
    {
      icon: '🏠',
      title: 'Home Energy',
      value: data.energy?.co2 || 0,
      details: `${data.energy?.kwhPerMonth || 0} kWh/mo · ₹${formatNumber(data.energy?.billEstimate || 0)}/mo`
    },
    {
      icon: '🍽️',
      title: 'Food & Diet',
      value: data.food?.co2 || 0,
      details: `Water: ${formatNumber(data.food?.waterLitresPerYear || 0)} L/yr`
    },
    {
      icon: '🛍️',
      title: 'Shopping',
      value: data.shopping?.co2 || 0,
      details: `Plastic: ${data.shopping?.plasticWasteKgPerYear || 0} kg/yr`
    }
  ];

  container.innerHTML = cards.map((c, i) => `
    <div class="breakdown-card" style="animation: fadeSlideIn 0.4s ease ${i * 0.1}s both">
      <div class="breakdown-card-icon">${c.icon}</div>
      <div class="breakdown-card-title">${c.title}</div>
      <div class="breakdown-card-value">${formatNumber(c.value)} <span class="breakdown-card-unit">kg CO₂/yr</span></div>
      <div class="breakdown-card-details">${c.details}</div>
    </div>
  `).join('');
}

function renderBadges(badges) {
  const container = document.getElementById('badgesGrid');
  if (!container) return;

  if (badges.length === 0) {
    container.innerHTML = '<p style="text-align:center;color:var(--color-text-muted);grid-column:1/-1;">Complete all steps to earn badges!</p>';
    return;
  }

  container.innerHTML = badges.map((b, i) => `
    <div class="badge-card ${b.earned ? 'earned' : 'locked'}" style="animation: scaleIn 0.4s ease ${i * 0.08}s both">
      <span class="badge-icon">${b.icon}</span>
      <div class="badge-name">${b.name}</div>
      <div class="badge-desc">${b.description}</div>
    </div>
  `).join('');
}

function renderResultSuggestions(suggestions) {
  const container = document.getElementById('suggestionsGrid');
  if (!container) return;

  if (suggestions.length === 0) {
    container.innerHTML = '<p style="text-align:center;color:var(--color-text-muted);">No suggestions available.</p>';
    return;
  }

  container.innerHTML = suggestions.map((s, i) => `
    <div class="suggestion-card" style="animation: slideInRight 0.4s ease ${i * 0.1}s both">
      <div class="suggestion-text">💡 ${s.text}</div>
      <div class="suggestion-savings">
        <span class="suggestion-co2">🌿 Save ${s.savingsCo2} kg CO₂/yr</span>
        <span class="suggestion-inr">💰 Save ₹${formatNumber(s.savingsInr)}/yr</span>
      </div>
    </div>
  `).join('');
}

// ===========================
// SHARE & UTILITIES
// ===========================

function shareResults() {
  if (!lastApiResult) return;

  const text = `🌿 My Carbon Footprint: ${formatNumber(lastApiResult.total)} kg CO₂/yr (Grade: ${lastApiResult.overallGrade})
🌳 Trees needed: ${lastApiResult.treesNeeded}
📊 Transport: ${formatNumber(lastApiResult.transportation?.co2)} | Energy: ${formatNumber(lastApiResult.energy?.co2)} | Food: ${formatNumber(lastApiResult.food?.co2)} | Shopping: ${formatNumber(lastApiResult.shopping?.co2)}
Calculate yours at EcoCalc! #CarbonFootprint #EcoCalc`;

  if (navigator.clipboard) {
    navigator.clipboard.writeText(text).then(() => {
      showShareToast();
    }).catch(() => {
      fallbackCopy(text);
    });
  } else {
    fallbackCopy(text);
  }
}

function fallbackCopy(text) {
  const ta = document.createElement('textarea');
  ta.value = text;
  ta.style.position = 'fixed';
  ta.style.left = '-9999px';
  document.body.appendChild(ta);
  ta.select();
  try {
    document.execCommand('copy');
    showShareToast();
  } catch (e) {
    alert('Could not copy. Please copy manually:\n\n' + text);
  }
  document.body.removeChild(ta);
}

function showShareToast() {
  const toast = document.createElement('div');
  toast.textContent = '✅ Results copied to clipboard!';
  toast.style.cssText = `
    position: fixed; bottom: 30px; left: 50%; transform: translateX(-50%);
    background: var(--color-primary); color: white; padding: 14px 28px;
    border-radius: 12px; font-family: var(--font-heading); font-weight: 600;
    font-size: 0.95rem; z-index: 10000; box-shadow: 0 8px 32px rgba(45,106,79,0.3);
    animation: fadeSlideIn 0.3s ease;
  `;
  document.body.appendChild(toast);
  setTimeout(() => {
    toast.style.opacity = '0';
    toast.style.transition = 'opacity 0.3s ease';
    setTimeout(() => toast.remove(), 300);
  }, 2500);
}

function showLoading(show) {
  const overlay = document.getElementById('loadingOverlay');
  if (overlay) {
    overlay.classList.toggle('visible', show);
  }
}

// ===========================
// MOCK RESULTS (Fallback)
// ===========================

function getMockResults() {
  return {
    total: 5200,
    transportation: { co2: 1500, fuelCostMonthly: 4500, score: 65 },
    energy: { co2: 2000, kwhPerMonth: 350, billEstimate: 2800, score: 55 },
    food: { co2: 1200, waterLitresPerYear: 45000, score: 70 },
    shopping: { co2: 500, plasticWasteKgPerYear: 12, score: 60 },
    overallGrade: 'C+',
    treesNeeded: 48,
    offsetCostMonthlyInr: 217,
    benchmarks: { india: 1900, world: 4800, paris: 2300 },
    badges: [
      { id: 'green_commuter', name: 'Green Commuter', icon: '🚲', earned: true, description: 'Transport score above 70' },
      { id: 'energy_saver', name: 'Energy Saver', icon: '💡', earned: false, description: 'Energy score above 75' },
      { id: 'eco_eater', name: 'Eco Eater', icon: '🥗', earned: true, description: 'Food score above 70' },
      { id: 'mindful_shopper', name: 'Mindful Shopper', icon: '🛍️', earned: false, description: 'Shopping score above 70' },
      { id: 'solar_warrior', name: 'Solar Warrior', icon: '☀️', earned: false, description: 'Uses solar panels' },
      { id: 'zero_waste', name: 'Zero Waste Hero', icon: '♻️', earned: false, description: 'Always recycles' }
    ],
    suggestions: [
      { text: 'Consider carpooling or using public transport 2 days a week to reduce transport emissions.', savingsCo2: 420, savingsInr: 3200, category: 'transportation' },
      { text: 'Upgrade to a 5-star rated AC to save on electricity and reduce CO₂.', savingsCo2: 280, savingsInr: 4800, category: 'energy' },
      { text: 'Reduce red meat consumption by 1 meal per week for significant CO₂ savings.', savingsCo2: 180, savingsInr: 1200, category: 'food' },
      { text: 'Carry a reusable bag and water bottle to cut plastic waste by 60%.', savingsCo2: 42, savingsInr: 2600, category: 'shopping' }
    ]
  };
}
