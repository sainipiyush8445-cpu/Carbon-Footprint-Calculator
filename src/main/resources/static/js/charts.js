/* ============================================
   EcoCalc v2 — Chart & Visualization Library
   ============================================ */

/**
 * Format a number with locale-aware separators
 */
function formatNumber(n) {
  if (n == null || isNaN(n)) return '0';
  return Number(n).toLocaleString('en-IN');
}

/**
 * Draw an animated donut chart on a canvas element
 * @param {string} canvasId - Canvas element ID
 * @param {Array<{label: string, value: number}>} data - Chart segments
 * @param {string[]} colors - Array of colors for each segment
 */
function drawDonutChart(canvasId, data, colors) {
  const canvas = document.getElementById(canvasId);
  if (!canvas) return;

  const ctx = canvas.getContext('2d');
  const dpr = window.devicePixelRatio || 1;

  // Set canvas size
  const size = Math.min(canvas.parentElement.offsetWidth, 260);
  canvas.width = size * dpr;
  canvas.height = size * dpr;
  canvas.style.width = size + 'px';
  canvas.style.height = size + 'px';
  ctx.scale(dpr, dpr);

  const centerX = size / 2;
  const centerY = size / 2;
  const outerRadius = size / 2 - 10;
  const innerRadius = outerRadius * 0.62;
  const total = data.reduce((sum, d) => sum + d.value, 0);

  if (total === 0) {
    // Empty state
    ctx.clearRect(0, 0, size, size);
    ctx.beginPath();
    ctx.arc(centerX, centerY, outerRadius, 0, Math.PI * 2);
    ctx.arc(centerX, centerY, innerRadius, 0, Math.PI * 2, true);
    ctx.fillStyle = 'rgba(45, 106, 79, 0.06)';
    ctx.fill();

    ctx.font = '600 16px Outfit, sans-serif';
    ctx.fillStyle = '#95A5A0';
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    ctx.fillText('No data', centerX, centerY);
    return;
  }

  // Animation
  let animProgress = 0;
  const animDuration = 1200;
  const startTime = performance.now();

  function easeOutCubic(t) {
    return 1 - Math.pow(1 - t, 3);
  }

  function animate(now) {
    const elapsed = now - startTime;
    animProgress = Math.min(1, elapsed / animDuration);
    const eased = easeOutCubic(animProgress);

    ctx.clearRect(0, 0, size, size);

    let startAngle = -Math.PI / 2;
    const totalAngle = Math.PI * 2 * eased;

    data.forEach((segment, i) => {
      const sliceAngle = (segment.value / total) * totalAngle;
      const endAngle = startAngle + sliceAngle;

      ctx.beginPath();
      ctx.arc(centerX, centerY, outerRadius, startAngle, endAngle);
      ctx.arc(centerX, centerY, innerRadius, endAngle, startAngle, true);
      ctx.closePath();
      ctx.fillStyle = colors[i] || '#ccc';
      ctx.fill();

      // Gap between segments
      if (data.length > 1) {
        ctx.beginPath();
        ctx.arc(centerX, centerY, outerRadius, endAngle - 0.02, endAngle + 0.02);
        ctx.arc(centerX, centerY, innerRadius, endAngle + 0.02, endAngle - 0.02, true);
        ctx.closePath();
        ctx.fillStyle = '#FEFAE0';
        ctx.fill();
      }

      startAngle = endAngle;
    });

    // Center text
    const displayTotal = Math.round(total * eased);
    ctx.font = '800 28px Outfit, sans-serif';
    ctx.fillStyle = '#1B4332';
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    ctx.fillText(formatNumber(displayTotal), centerX, centerY - 8);

    ctx.font = '500 12px Inter, sans-serif';
    ctx.fillStyle = '#95A5A0';
    ctx.fillText('kg CO₂/yr', centerX, centerY + 16);

    if (animProgress < 1) {
      requestAnimationFrame(animate);
    }
  }

  requestAnimationFrame(animate);
}

/**
 * Render chart legend items
 * @param {string} containerId - Container element ID
 * @param {Array<{label: string, value: number}>} data
 * @param {string[]} colors
 */
function renderLegend(containerId, data, colors) {
  const container = document.getElementById(containerId);
  if (!container) return;

  const total = data.reduce((sum, d) => sum + d.value, 0);

  container.innerHTML = data.map((d, i) => {
    const pct = total > 0 ? Math.round((d.value / total) * 100) : 0;
    return `
      <div class="legend-item" style="animation: slideInRight 0.4s ease ${i * 0.1}s both">
        <span class="legend-color" style="background: ${colors[i]}"></span>
        <span class="legend-text">${d.label} (${pct}%)</span>
        <span class="legend-value">${formatNumber(d.value)} kg</span>
      </div>
    `;
  }).join('');
}

/**
 * Draw horizontal comparison bars
 * @param {string} containerId
 * @param {number} userTotal
 * @param {{india: number, world: number, paris: number}} benchmarks
 */
function drawComparisonBars(containerId, userTotal, benchmarks) {
  const container = document.getElementById(containerId);
  if (!container) return;

  const items = [
    { label: '🧑 You', value: userTotal, cls: 'you' },
    { label: '🇮🇳 India Avg', value: benchmarks.india, cls: 'india' },
    { label: '🌍 World Avg', value: benchmarks.world, cls: 'world' },
    { label: '🎯 Paris Goal', value: benchmarks.paris, cls: 'paris' }
  ];

  const maxVal = Math.max(...items.map(i => i.value)) * 1.15;

  container.innerHTML = items.map((item, i) => {
    const pct = maxVal > 0 ? (item.value / maxVal) * 100 : 0;
    return `
      <div class="comparison-bar-item" style="animation: slideInRight 0.5s ease ${i * 0.15}s both">
        <div class="comparison-bar-header">
          <span class="comparison-bar-label">${item.label}</span>
          <span class="comparison-bar-value">${formatNumber(item.value)} kg CO₂/yr</span>
        </div>
        <div class="comparison-bar-track">
          <div class="comparison-bar-fill ${item.cls}" style="width: 0%" data-width="${pct}%"></div>
        </div>
      </div>
    `;
  }).join('');

  // Animate bars after render
  requestAnimationFrame(() => {
    setTimeout(() => {
      container.querySelectorAll('.comparison-bar-fill').forEach(bar => {
        bar.style.width = bar.dataset.width;
      });
    }, 100);
  });
}

/**
 * Draw a circular progress ring using CSS conic-gradient
 * @param {string} containerId - Container element ID
 * @param {number} score - Score value (0-100)
 * @param {string} label - Label text below the ring
 * @param {string} color - Primary color for the ring
 */
function drawScoreRing(containerId, score, label, color) {
  const container = document.getElementById(containerId);
  if (!container) return;

  score = Math.max(0, Math.min(100, Math.round(score)));

  const ringHTML = `
    <div class="score-ring">
      <div class="score-ring-circle" style="background: conic-gradient(${color} 0deg, ${color} 0deg, rgba(45,106,79,0.08) 0deg, rgba(45,106,79,0.08) 360deg)" data-score="${score}" data-color="${color}">
        <span class="score-ring-value">0</span>
      </div>
      <span class="score-ring-label">${label}</span>
    </div>
  `;

  container.innerHTML = ringHTML;

  // Animate the ring
  const circle = container.querySelector('.score-ring-circle');
  const valueEl = container.querySelector('.score-ring-value');
  const targetDeg = (score / 100) * 360;
  const duration = 1200;
  const startTime = performance.now();

  function easeOutCubic(t) {
    return 1 - Math.pow(1 - t, 3);
  }

  function animateRing(now) {
    const elapsed = now - startTime;
    const progress = Math.min(1, elapsed / duration);
    const eased = easeOutCubic(progress);

    const currentDeg = targetDeg * eased;
    const currentScore = Math.round(score * eased);

    circle.style.background = `conic-gradient(${color} 0deg, ${color} ${currentDeg}deg, rgba(45,106,79,0.08) ${currentDeg}deg, rgba(45,106,79,0.08) 360deg)`;
    valueEl.textContent = currentScore;

    if (progress < 1) {
      requestAnimationFrame(animateRing);
    }
  }

  requestAnimationFrame(animateRing);
}

/**
 * Draw a semi-circular gauge meter using canvas
 * @param {string} containerId
 * @param {number} value - Current value
 * @param {number} max - Maximum value
 * @param {string} label
 */
function drawGaugeMeter(containerId, value, max, label) {
  const container = document.getElementById(containerId);
  if (!container) return;

  container.innerHTML = '<canvas></canvas><div class="gauge-label"></div>';
  const canvas = container.querySelector('canvas');
  const labelEl = container.querySelector('.gauge-label');
  const ctx = canvas.getContext('2d');
  const dpr = window.devicePixelRatio || 1;

  const width = 200;
  const height = 120;
  canvas.width = width * dpr;
  canvas.height = height * dpr;
  canvas.style.width = width + 'px';
  canvas.style.height = height + 'px';
  ctx.scale(dpr, dpr);

  const centerX = width / 2;
  const centerY = height - 10;
  const radius = 80;
  const lineWidth = 12;
  const startAngle = Math.PI;
  const endAngle = 2 * Math.PI;
  const ratio = Math.min(1, Math.max(0, value / max));

  // Animate
  const duration = 1200;
  const startTime = performance.now();

  function easeOutCubic(t) {
    return 1 - Math.pow(1 - t, 3);
  }

  function animate(now) {
    const elapsed = now - startTime;
    const progress = Math.min(1, elapsed / duration);
    const eased = easeOutCubic(progress);
    const currentRatio = ratio * eased;

    ctx.clearRect(0, 0, width, height);

    // Background arc
    ctx.beginPath();
    ctx.arc(centerX, centerY, radius, startAngle, endAngle);
    ctx.lineWidth = lineWidth;
    ctx.strokeStyle = 'rgba(45, 106, 79, 0.08)';
    ctx.lineCap = 'round';
    ctx.stroke();

    // Value arc
    const valueAngle = startAngle + (endAngle - startAngle) * currentRatio;
    const gradient = ctx.createLinearGradient(0, centerY, width, centerY);
    gradient.addColorStop(0, '#52B788');
    gradient.addColorStop(0.5, '#D4A373');
    gradient.addColorStop(1, '#E07A5F');

    ctx.beginPath();
    ctx.arc(centerX, centerY, radius, startAngle, valueAngle);
    ctx.lineWidth = lineWidth;
    ctx.strokeStyle = gradient;
    ctx.lineCap = 'round';
    ctx.stroke();

    // Needle
    const needleAngle = startAngle + (endAngle - startAngle) * currentRatio;
    const needleLen = radius - 20;
    const nx = centerX + needleLen * Math.cos(needleAngle);
    const ny = centerY + needleLen * Math.sin(needleAngle);

    ctx.beginPath();
    ctx.moveTo(centerX, centerY);
    ctx.lineTo(nx, ny);
    ctx.lineWidth = 2;
    ctx.strokeStyle = '#1B4332';
    ctx.lineCap = 'round';
    ctx.stroke();

    // Center dot
    ctx.beginPath();
    ctx.arc(centerX, centerY, 5, 0, Math.PI * 2);
    ctx.fillStyle = '#1B4332';
    ctx.fill();

    // Value text
    ctx.font = '700 20px Outfit, sans-serif';
    ctx.fillStyle = '#1B4332';
    ctx.textAlign = 'center';
    ctx.textBaseline = 'bottom';
    ctx.fillText(formatNumber(Math.round(value * eased)), centerX, centerY - 15);

    if (progress < 1) {
      requestAnimationFrame(animate);
    }
  }

  requestAnimationFrame(animate);
  labelEl.textContent = label;
  labelEl.style.cssText = 'text-align:center;font:600 0.85rem Outfit,sans-serif;color:#52796F;margin-top:4px;';
}

/**
 * Get a color based on emission comparison level
 * @param {number} value - User emission value
 * @returns {string} Color hex code
 */
function getComparisonColor(value) {
  if (value <= 2300) return '#2D6A4F';      // Below Paris goal — excellent
  if (value <= 4000) return '#52B788';      // Moderate
  if (value <= 6000) return '#D4A373';      // Above average
  if (value <= 8000) return '#E07A5F';      // High
  return '#BC4749';                          // Very high
}
