const tagChart = document.getElementById("tag-chart")

new Chart(tagChart, {
    type: "bar",
    data: {
        labels: ["Nature", "Food", "Cars"],
    datasets: [{
            label: "Number of Images",
            data: [100, 200, 300],
            borderRadius: 5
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