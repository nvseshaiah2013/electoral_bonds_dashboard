const DENOMINATION_MAP = {
    "ONE_THOUSAND": 1000,
    "TEN_THOUSAND": 10000,
    "ONE_LAKH": 100000,
    "TEN_LAKH": 1000000,
    "ONE_CRORE": 10000000
};

// Palette of colors for the pie chart (Diverse Theme)
const CHART_COLORS = [
    '#ef4444', // Red
    '#f97316', // Orange
    '#f59e0b', // Amber
    '#84cc16', // Lime
    '#10b981', // Emerald
    '#06b6d4', // Cyan
    '#3b82f6', // Blue
    '#6366f1', // Indigo
    '#8b5cf6', // Violet
    '#d946ef'  // Fuchsia
];

let allCompanies = [];
let allParties = [];

const formatCurrency = (amount) => {
    return new Intl.NumberFormat('en-IN', {
        style: 'currency',
        currency: 'INR',
        maximumFractionDigits: 0
    }).format(amount);
};

const fetchData = async () => {
    try {
        const [buyersRes, redeemersRes] = await Promise.all([
            fetch('/read-buyers'),
            fetch('/read-redeemers')
        ]);

        const buyers = await buyersRes.json();
        const redeemers = await redeemersRes.json();

        processBuyers(buyers);
        processRedeemers(redeemers);

    } catch (error) {
        console.error("Error fetching data:", error);
    }
};

const processBuyers = (buyers) => {
    const companyMap = new Map();
    let totalPurchased = 0;

    buyers.forEach(buyer => {
        const amount = DENOMINATION_MAP[buyer.denomination] || 0;
        totalPurchased += amount;
        const name = buyer.nameOfPurchaser;

        if (companyMap.has(name)) {
            const current = companyMap.get(name);
            companyMap.set(name, {
                amount: current.amount + amount,
                count: current.count + 1
            });
        } else {
            companyMap.set(name, { amount, count: 1 });
        }
    });

    // Convert to array and sort
    allCompanies = Array.from(companyMap.entries())
        .map(([name, data]) => ({ name, ...data }))
        .sort((a, b) => b.amount - a.amount);

    // Update Summary
    document.getElementById('total-purchased').textContent = formatCurrency(totalPurchased);
    if (allCompanies.length > 0) {
        document.getElementById('top-donor').textContent = allCompanies[0].name;
        document.getElementById('top-donor-amount').textContent = formatCurrency(allCompanies[0].amount);
    }

    // Update Chart
    renderChart('companiesChart', allCompanies.slice(0, 10), 'Top 10 Companies by Purchase Amount');

    // Update Table
    updateTable('companies-table', allCompanies, 'company');
};

const processRedeemers = (redeemers) => {
    const partyMap = new Map();
    let totalRedeemed = 0;

    redeemers.forEach(redeemer => {
        const amount = DENOMINATION_MAP[redeemer.denomination] || 0;
        totalRedeemed += amount;
        const name = redeemer.nameOfPoliticalParty;

        if (partyMap.has(name)) {
            const current = partyMap.get(name);
            partyMap.set(name, {
                amount: current.amount + amount,
                count: current.count + 1
            });
        } else {
            partyMap.set(name, { amount, count: 1 });
        }
    });

    // Convert to array and sort
    allParties = Array.from(partyMap.entries())
        .map(([name, data]) => ({ name, ...data }))
        .sort((a, b) => b.amount - a.amount);

    // Update Summary
    document.getElementById('total-redeemed').textContent = formatCurrency(totalRedeemed);
    if (allParties.length > 0) {
        document.getElementById('top-receiver').textContent = allParties[0].name;
        document.getElementById('top-receiver-amount').textContent = formatCurrency(allParties[0].amount);
    }

    // Update Chart
    renderChart('partiesChart', allParties.slice(0, 10), 'Top 10 Parties by Redeemed Amount');

    // Update Table
    updateTable('parties-table', allParties, 'party');
};

const renderChart = (canvasId, data, label) => {
    const ctx = document.getElementById(canvasId).getContext('2d');
    new Chart(ctx, {
        type: 'pie',
        data: {
            labels: data.map(d => d.name),
            datasets: [{
                label: 'Amount (₹)',
                data: data.map(d => d.amount),
                backgroundColor: CHART_COLORS,
                borderColor: '#1e293b',
                borderWidth: 2
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    display: true,
                    position: 'right',
                    labels: {
                        color: '#94a3b8',
                        font: {
                            size: 11
                        },
                        padding: 20
                    }
                },
                title: {
                    display: true,
                    text: label,
                    color: '#f8fafc',
                    font: {
                        size: 16
                    },
                    padding: {
                        bottom: 20
                    }
                },
                tooltip: {
                    callbacks: {
                        label: function (context) {
                            let label = context.label || '';
                            if (label) {
                                label += ': ';
                            }
                            if (context.parsed !== null) {
                                label += formatCurrency(context.parsed);
                            }
                            return label;
                        }
                    }
                }
            }
        }
    });
};

const updateTable = (tableId, data, type) => {
    const tbody = document.querySelector(`#${tableId} tbody`);
    tbody.innerHTML = '';

    if (data.length === 0) {
        const tr = document.createElement('tr');
        tr.innerHTML = `<td colspan="3" style="text-align:center; color: var(--text-secondary);">No results found</td>`;
        tbody.appendChild(tr);
        return;
    }

    data.forEach(row => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
            <td><span class="clickable-name" onclick="openDetails('${row.name}', '${type}')">${row.name}</span></td>
            <td>${formatCurrency(row.amount)}</td>
            <td>${row.count}</td>
        `;
        tbody.appendChild(tr);
    });
};

// Modal Logic
const modal = document.getElementById("details-modal");
const span = document.getElementsByClassName("close-modal")[0];

span.onclick = function () {
    modal.style.display = "none";
}

window.onclick = function (event) {
    if (event.target == modal) {
        modal.style.display = "none";
    }
}

async function openDetails(name, type) {
    const modalTitle = document.getElementById('modal-title');
    const modalSummary = document.getElementById('modal-summary');
    const modalTableBody = document.querySelector('#modal-table tbody');
    const counterpartyHeader = document.getElementById('modal-counterparty-header');

    modalTitle.textContent = "Loading...";
    modalSummary.textContent = "";
    modalTableBody.innerHTML = "";
    modal.style.display = "block";

    try {
        let url;
        if (type === 'company') {
            url = `/companies-summary/?companyName=${encodeURIComponent(name)}`;
            counterpartyHeader.textContent = "Redeemed By (Party)";
        } else {
            url = `/parties-summary/?partyName=${encodeURIComponent(name)}`;
            counterpartyHeader.textContent = "Bought By (Company)";
        }

        const response = await fetch(url);
        const data = await response.json();

        modalTitle.textContent = type === 'company' ? data.nameOfCompany : data.nameOfParty;
        modalSummary.textContent = `Total Amount: ${formatCurrency(data.amount)}`;

        if (data.bonds && data.bonds.length > 0) {
            data.bonds.forEach(bond => {
                const tr = document.createElement('tr');
                const amount = DENOMINATION_MAP[bond.denomination] || 0;

                let counterparty = "";
                if (type === 'company') {
                    counterparty = bond.nameOfRedeemer || "-";
                } else {
                    counterparty = bond.nameOfBuyer || "-";
                }

                tr.innerHTML = `
                    <td>${bond.bondNumber}</td>
                    <td>${formatCurrency(amount)}</td>
                    <td>${bond.dateOfPurchase || '-'}</td>
                    <td>${bond.dateOfRedemption || '-'}</td>
                    <td>${counterparty}</td>
                `;
                modalTableBody.appendChild(tr);
            });
        } else {
            const tr = document.createElement('tr');
            tr.innerHTML = `<td colspan="5" style="text-align:center;">No bond details found</td>`;
            modalTableBody.appendChild(tr);
        }

    } catch (error) {
        console.error("Error fetching details:", error);
        modalTitle.textContent = "Error";
        modalSummary.textContent = "Failed to load details.";
    }
}

// Search Event Listeners
document.getElementById('party-search').addEventListener('input', (e) => {
    const term = e.target.value.toLowerCase();
    const filtered = allParties.filter(p => p.name.toLowerCase().includes(term));
    updateTable('parties-table', filtered, 'party');
});

document.getElementById('company-search').addEventListener('input', (e) => {
    const term = e.target.value.toLowerCase();
    const filtered = allCompanies.filter(c => c.name.toLowerCase().includes(term));
    updateTable('companies-table', filtered, 'company');
});

// Initialize
document.addEventListener('DOMContentLoaded', fetchData);
