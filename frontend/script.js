const marketData = {
  wheat: [
    { mandi: 'Karnal', state: 'Haryana', min: 2380, max: 2450, modal: 2430 },
    { mandi: 'Ludhiana', state: 'Punjab', min: 2360, max: 2420, modal: 2390 },
    { mandi: 'Agra', state: 'Uttar Pradesh', min: 2330, max: 2390, modal: 2365 }
  ],
  rice: [
    { mandi: 'Nellore', state: 'Andhra Pradesh', min: 2360, max: 2440, modal: 2400 },
    { mandi: 'Kolkata', state: 'West Bengal', min: 2220, max: 2310, modal: 2280 },
    { mandi: 'Bangalore', state: 'Karnataka', min: 2390, max: 2500, modal: 2465 }
  ],
  tomato: [
    { mandi: 'Mumbai', state: 'Maharashtra', min: 4600, max: 5100, modal: 4850 },
    { mandi: 'Ahmedabad', state: 'Gujarat', min: 4300, max: 4700, modal: 4500 },
    { mandi: 'Hyderabad', state: 'Telangana', min: 4400, max: 4950, modal: 4680 }
  ],
  cotton: [
    { mandi: 'Surat', state: 'Gujarat', min: 10200, max: 10800, modal: 10550 },
    { mandi: 'Nanded', state: 'Maharashtra', min: 10100, max: 10700, modal: 10470 },
    { mandi: 'Nagpur', state: 'Maharashtra', min: 10050, max: 10650, modal: 10420 }
  ]
};

const advisoryData = {
  wheat: {
    title: 'Wheat Advisory',
    description: 'Monitor rust and aphids. Apply fungicide after sunset and maintain balanced irrigation.',
    recommendation: 'Spray Azoxystrobin 25% WG at 500 g/acre with 200 litres of water.',
    safety: 'Use protective gloves and avoid spraying during windy conditions.'
  },
  rice: {
    title: 'Rice Advisory',
    description: 'Check for blast and sheath blight symptoms. Keep fields drained when necessary.',
    recommendation: 'Apply Tricyclazole 75% WP at 300 g/acre and maintain proper spacing.',
    safety: 'Wear a mask and wash hands after handling pesticides.'
  },
  tomato: {
    title: 'Tomato Advisory',
    description: 'Prevent fruit borer and early blight with timely sprays.',
    recommendation: 'Use Chlorantraniliprole 18.5% SC at 60 ml/acre plus Azoxystrobin 25% WG at 200 g/acre.',
    safety: 'Avoid harvesting within 7 days of the spray.'
  },
  cotton: {
    title: 'Cotton Advisory',
    description: 'Manage bollworms and aphids with integrated pest control.',
    recommendation: 'Spray Emamectin benzoate 5% SG at 120 g/acre and monitor regularly.',
    safety: 'Do not mix with alkaline products and store chemicals safely.'
  }
};

const newsItems = [
  {
    title: 'Government announces MSP hike for wheat and rice',
    summary: 'New minimum support prices aim to improve farmer incomes this season.',
    category: 'Policy'
  },
  {
    title: 'Monsoon outlook favorable in central India',
    summary: 'Weather agencies predict timely rains, supporting Kharif sowing.',
    category: 'Weather'
  },
  {
    title: 'Training workshops for pesticide safety',
    summary: 'Local extension centers are hosting farmer awareness sessions.',
    category: 'Advisory'
  }
];

let listings = [];

const cropSelect = document.getElementById('cropSelect');
const priceTableBody = document.querySelector('#priceTable tbody');
const listingContainer = document.getElementById('listingContainer');
const sellForm = document.getElementById('sellForm');
const advisoryCropSelect = document.getElementById('advisoryCropSelect');
const adviceButton = document.getElementById('adviceButton');
const advisoryContent = document.getElementById('advisoryContent');
const newsGrid = document.getElementById('newsGrid');
const verifyForm = document.getElementById('verifyForm');
const csvFileInput = document.getElementById('csvFileInput');
const stateFilter = document.getElementById('stateFilter');
const mandiFilter = document.getElementById('mandiFilter');
const priceInsight = document.getElementById('priceInsight');

function renderMarketPrices(cropKey) {
  const rows = marketData[cropKey] || [];
  const stateQuery = stateFilter ? stateFilter.value.trim().toLowerCase() : '';
  const mandiQuery = mandiFilter ? mandiFilter.value.trim().toLowerCase() : '';

  const filteredRows = rows.filter(entry => {
    const stateMatch = !stateQuery || (entry.state || '').toLowerCase().includes(stateQuery);
    const mandiMatch = !mandiQuery || (entry.mandi || '').toLowerCase().includes(mandiQuery);
    return stateMatch && mandiMatch;
  });

  if (filteredRows.length === 0) {
    priceTableBody.innerHTML = '<tr><td colspan="5">No records match current filters.</td></tr>';
    if (priceInsight) {
      priceInsight.textContent = 'No best/lowest mandi available for current filters.';
    }
    return;
  }

  const highestModal = Math.max(...filteredRows.map(row => Number(row.modal) || 0));
  const lowestModal = Math.min(...filteredRows.map(row => Number(row.modal) || 0));
  const highestEntry = filteredRows.find(row => (Number(row.modal) || 0) === highestModal);
  const lowestEntry = filteredRows.find(row => (Number(row.modal) || 0) === lowestModal);

  priceTableBody.innerHTML = filteredRows.map(entry => {
    const modal = Number(entry.modal) || 0;
    let modalTag = '';
    if (modal === highestModal) {
      modalTag = ' <small>(Highest)</small>';
    } else if (modal === lowestModal) {
      modalTag = ' <small>(Lowest)</small>';
    }
    return `
    <tr>
      <td>${entry.mandi}</td>
      <td>${entry.state}</td>
      <td>₹${entry.min}</td>
      <td>₹${entry.max}</td>
      <td>₹${entry.modal}${modalTag}</td>
    </tr>
  `;
  }).join('');

  if (priceInsight && highestEntry && lowestEntry) {
    priceInsight.textContent = `Best mandi: ${highestEntry.mandi} (₹${highestEntry.modal}) | Lowest mandi: ${lowestEntry.mandi} (₹${lowestEntry.modal})`;
  }
}

function renderListings() {
  if (!listingContainer) return;
  listingContainer.innerHTML = listings.map(listing => `
    <div class="market-listing">
      <h4>${listing.crop}</h4>
      <p><strong>Seller:</strong> ${listing.seller}</p>
      <p><strong>Quantity:</strong> ${listing.qty} quintals</p>
      <p><strong>Price:</strong> ₹${listing.price} / qtl</p>
      <p><strong>Location:</strong> ${listing.location}</p>
    </div>
  `).join('');
}

async function loadMarketplaceListings() {
  try {
    const response = await fetch('/api/marketplace', {
      method: 'GET',
      credentials: 'same-origin'
    });

    if (!response.ok) {
      if (response.status === 401 || response.status === 403) {
        listingContainer.innerHTML = '<p>Please log in to view marketplace listings.</p>';
        return;
      }
      throw new Error('Failed to fetch marketplace listings.');
    }

    const data = await response.json();
    listings = Array.isArray(data) ? data : [];
    renderListings();
  } catch (error) {
    listingContainer.innerHTML = `<p>Could not load listings: ${error.message}</p>`;
  }
}

function renderNews() {
  if (!newsGrid) return;
  newsGrid.innerHTML = newsItems.map(item => `
    <div class="news-card">
      <h4>${item.title}</h4>
      <p>${item.summary}</p>
      <small>${item.category}</small>
    </div>
  `).join('');
}

function showAdvisory(cropKey) {
  const detail = advisoryData[cropKey];
  advisoryContent.innerHTML = detail ? `
    <h4>${detail.title}</h4>
    <p>${detail.description}</p>
    <p><strong>Recommendation:</strong> ${detail.recommendation}</p>
    <p><strong>Safety:</strong> ${detail.safety}</p>
  ` : '<p>No advisory available for this crop.</p>';
}

    function normalizeCropKey(cropName) {
      return cropName.trim().toLowerCase();
    }

    function addCropOption(cropKey) {
      if (![...cropSelect.options].some(option => option.value === cropKey)) {
        const option = document.createElement('option');
        option.value = cropKey;
        option.textContent = cropKey.charAt(0).toUpperCase() + cropKey.slice(1);
        cropSelect.appendChild(option);
      }
    }

function parseCSVLine(line) {
  const values = [];
  let current = '';
  let inQuotes = false;
  for (let i = 0; i < line.length; i += 1) {
    const char = line[i];
    if (char === '"') {
      if (inQuotes && line[i + 1] === '"') {
        current += '"';
        i += 1;
      } else {
        inQuotes = !inQuotes;
      }
    } else if (char === ',' && !inQuotes) {
      values.push(current.trim());
      current = '';
    } else {
      current += char;
    }
  }
  values.push(current.trim());
  return values;
}

function normalizeHeaderName(header) {
  return header.trim().toLowerCase().replace(/[\s_-]/g, '');
}

function getField(row, aliases) {
  const key = Object.keys(row).find(k => aliases.includes(k));
  return key ? row[key] : '';
}

function parseCSV(text) {
  const lines = text.trim().split(/\r?\n/).filter(Boolean);
  if (lines.length < 2) return [];
  const headers = parseCSVLine(lines[0]).map(normalizeHeaderName);

  return lines.slice(1).map(line => {
    const values = parseCSVLine(line);
    const rawRow = {};
    headers.forEach((header, index) => {
      rawRow[header] = (values[index] || '').trim();
    });

    return {
      crop: getField(rawRow, ['crop', 'cropname', 'commodity']),
      mandi: getField(rawRow, ['mandi', 'market', 'marketname']),
      state: getField(rawRow, ['state', 'location', 'district']),
      min: getField(rawRow, ['min', 'minimum', 'minprice']),
      max: getField(rawRow, ['max', 'maximum', 'maxprice']),
      modal: getField(rawRow, ['modal', 'modalprice', 'price'])
    };
  }).filter(row => row.crop && row.mandi && row.state && row.min && row.max && row.modal);
}

function importMarketDataFromCSV(file) {
  const reader = new FileReader();
  reader.onload = () => {
    const entries = parseCSV(reader.result);
    let importedCount = 0;
    let firstImportedCrop = '';

    entries.forEach(row => {
      const cropKey = normalizeCropKey(row.crop);
      const entry = {
        mandi: row.mandi,
        state: row.state,
        min: Number(row.min) || 0,
        max: Number(row.max) || 0,
        modal: Number(row.modal) || 0
      };
      marketData[cropKey] = marketData[cropKey] || [];
      marketData[cropKey].push(entry);
      addCropOption(cropKey);
      if (!firstImportedCrop) {
        firstImportedCrop = cropKey;
      }
      importedCount += 1;
    });

    if (importedCount > 0) {
      if (firstImportedCrop) {
        cropSelect.value = firstImportedCrop;
      }
      renderMarketPrices(cropSelect.value);
      alert(`Imported ${importedCount} market rows from CSV and updated the table.`);
    } else {
      alert('No valid CSV rows found. Use columns like crop, mandi, state, min, max, modal (or close variants like cropname/minprice/maxprice/modalprice).');
    }
  };
  reader.readAsText(file);
}
cropSelect.addEventListener('change', () => {
  renderMarketPrices(cropSelect.value);
});
if (stateFilter) {
  stateFilter.addEventListener('input', () => renderMarketPrices(cropSelect.value));
}
if (mandiFilter) {
  mandiFilter.addEventListener('input', () => renderMarketPrices(cropSelect.value));
}

sellForm.addEventListener('submit', event => {
  event.preventDefault();

  const newListing = {
    seller: document.getElementById('sellerName').value.trim(),
    crop: document.getElementById('cropName').value.trim(),
    qty: Number(document.getElementById('cropQty').value),
    price: Number(document.getElementById('expectedPrice').value),
    location: 'Local mandi'
  };

  fetch('/api/marketplace', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    credentials: 'same-origin',
    body: JSON.stringify(newListing)
  })
    .then(async response => {
      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(errorText || 'Failed to add listing.');
      }
      return response.json();
    })
    .then(createdListing => {
      listings.unshift(createdListing);
      renderListings();
      sellForm.reset();
      alert('Your listing has been added to the marketplace.');
    })
    .catch(error => {
      alert(`Listing failed: ${error.message}. Make sure you are logged in as a FARMER.`);
    });
});

adviceButton.addEventListener('click', () => {
  showAdvisory(advisoryCropSelect.value);
});

verifyForm.addEventListener('submit', event => {
  event.preventDefault();

  const payload = {
    name: document.getElementById('verifyName').value.trim(),
    email: document.getElementById('verifyEmail').value.trim(),
    phone: document.getElementById('verifyPhone').value.trim(),
    location: document.getElementById('verifyLocation').value.trim(),
    idType: document.getElementById('idType').value
  };

  fetch('/api/verification', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    credentials: 'same-origin',
    body: JSON.stringify(payload)
  })
    .then(async response => {
      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(errorText || 'Failed to submit verification request.');
      }
      return response.text();
    })
    .then(message => {
      alert(message || 'Verification request submitted successfully.');
      verifyForm.reset();
    })
    .catch(error => {
      alert(`Verification failed: ${error.message}`);
    });
});

renderMarketPrices(cropSelect.value);
loadMarketplaceListings();
renderNews();
showAdvisory(advisoryCropSelect.value);

if (csvFileInput) {
  csvFileInput.addEventListener('change', event => {
    const file = event.target.files && event.target.files[0];
    if (!file) return;
    importMarketDataFromCSV(file);
    csvFileInput.value = '';
  });
}

// Geolocation
function getLocation() {
  if (navigator.geolocation) {
    navigator.geolocation.getCurrentPosition(showPosition, showError);
  } else {
    alert("Geolocation is not supported by this browser.");
  }
}

function showPosition(position) {
  const lat = position.coords.latitude;
  const lon = position.coords.longitude;
  alert("Location captured: " + lat + ", " + lon);
  // Send to backend if needed
}

function showError(error) {
  alert("Error getting location: " + error.message);
}

// Call getLocation on page load or button
document.addEventListener('DOMContentLoaded', getLocation);
