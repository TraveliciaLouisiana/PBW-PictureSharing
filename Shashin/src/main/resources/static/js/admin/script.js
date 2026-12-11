const tagChart = document.getElementById("tag-chart")
const response = await fetch(tagChart.dataset.url);

if(!response.ok){
    throw new Error("Could not get statistics")
}

const tags = await response.json();

new Chart(tagChart, {
    type: "bar",
    data: {
        labels: tags.map(tag => tag.namaTag),
         datasets: [{
            label: "Number of Images",
            data : tags.map(tag => tag.count)
            }]
        },
    options: {
        responsive: true,
        maintainAspectRatio: false,

        scales: {
            y: {
                beginAtZero: true,
                ticks: {
                    precision: 0
                }
            }
        },

        plugins: {
            legend: {
                display: false
            }
        }
    }
});