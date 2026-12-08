document.addEventListener('DOMContentLoaded', function (){
    const currentBalance = (window.userBalance !== undefined && window.userBalance !== null) ? window.userBalance : 0;

    const ctxLine = document.getElementById('lineChart');
    if (ctxLine){
        const lineData = (currentBalance === 0)
            ? [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]
            : [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, currentBalance, null];

        new Chart(ctxLine.getContext('2d'), {
            type: 'line',
            data: {
                labels: ['Jan', 'Feb', 'Már', 'Ápr', 'Máj', 'Jún', 'Júl', 'Aug', 'Szept', 'Okt', 'Nov', 'Dec'],
                datasets: [{
                    label: 'Egyenleg (HUF)',
                    data: lineData,
                    borderColor: '#2563eb',
                    backgroundColor: 'rgba(37, 99, 235, 0.1)',
                    fill: true,
                    tension: 0.4
                }]
            },
            options: {
                responsive: true,
                plugins: {
                    legend: { display: false }
                }
            }
        });
    }

    const ctxPie = document.getElementById('pieChart');
    if (ctxPie){
        const hasExpenses = window.categoryData && window.categoryData.length > 0;

        const labels = hasExpenses ? window.categoryLabels : ['Nincs adat'];
        const data = hasExpenses ? window.categoryData : [1];
        const colors = hasExpenses
            ? ['#2563eb', '#10b981', '#f59e0b', '#8b5cf6', '#ef4444', '#06b6d4', '#64748b']
            : ['#e2e8f0'];

        new Chart(ctxPie.getContext('2d'), {
            type: 'doughnut',
            data: {
                labels: labels,
                datasets: [{
                    data: data,
                    backgroundColor: colors
                }]
            },
            options: {
                responsive: true
            }
        });
    }
});