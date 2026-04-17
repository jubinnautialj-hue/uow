const RankChartOption = {
    legend: {
        show: false
    },
    grid: {
        top: '5%',
        left: '3%',
        right: '3%',
        bottom: '10%',
        containLabel: true
    },
    xAxis: {
        type: 'value',
        splitNumber: 5,
        axisLabel: {
            textStyle: {
                fontSize: 8,
            },
            rotate: 50
        }
    },
    yAxis: {
        type: 'category',
        data: ['']
    },
    animationDuration: function (idx) {
        // 越往后的数据时长越大
        return idx * 500;
    },
    animationDurationUpdate: function (idx) {
        // 越往后的数据时长越大
        return idx * 300;
    },
    series: [
        {
            name: '省份',
            data: [0],
            type: 'bar',
            itemStyle: {
                color: '#3c95fe',
                shadowBlur: 4,
                shadowColor: '#3c95fe'
            }
        }
    ]
};

export {RankChartOption};