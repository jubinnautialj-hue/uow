import React from 'react';
import ReactECharts from 'echarts-for-react';
import echarts from 'echarts';
import ChinaJson from '../resouce/China.json';
import './China2DMap.less';

export default class China2DMap extends React.Component {
    componentDidMount() {
        echarts.registerMap('china', ChinaJson);
    };

    getMapOption = () =
> {
    let
    outdata = [];
    const {
    data
,
    visualMapMax
}
= this.props;
for (let i = 0; i < data.length; i++) {
    outdata.push({
        name: data[i]['c0'],
        value: data[i]['customer_customer_sum']
    });
}


let option = {
    tooltip: {
        show: true,
        formatter: function (params) {
            // var str = `
            // 	<div class="tooltip-content">
            // 		<div class="tooltip-content-p">
            // 			${params.name}
            // 		</div>
            // 		<div class="tooltip-content-customer">
            // 			<div class="tooltip-content-title">
            // 				Potential customers
            // 			</div>
            // 			<div class="tooltip-content-name">
            // 				${params.value}
            // 			</div>
            // 		</div>
            // 	</div>
            // 	`;
            // return str;
            return '&nbsp;&nbsp;' + params.name + '&nbsp;&nbsp;&nbsp;' + params.value + '&nbsp;&nbsp;';
        },
        extraCssText: 'padding:8px 8px 12px;'
    },
    visualMap: {
        left: 'right',
        min: 0,
        max: visualMapMax,
        inRange: {
            color: ['#f5f5f5', '#3c95ff'],
        },
        text: ['High', 'Low'],
        calculable: true
    },
    // geo: {
    // 	map: 'china',
    // 	show: true,
    // 	roam: false,
    // 	label: {
    // 		emphasis: {
    // 			show: false
    // 		}
    // 	},
    // 	itemStyle: {
    // 		normal: {
    // 			borderColor: 'rgba(0,63,140,0.2)',
    // 			shadowColor: 'rgba(0,63,140,0.2)',
    // 			shadowOffsetY: 20,
    // 			shadowBlur: 30
    // 		}
    // 	}
    // },
    series: [{
        type: 'map',
        map: 'china',
        aspectScale: 0.75,
        // roam: true,
        zoom: 1.2,
        label: {
            normal: {
                show: false,
            },
            emphasis: {
                show: false,
            }
        },
        itemStyle: {
            normal: {
                areaColor: '#B2CAE0',
                borderColor: '#fff',
                borderWidth: 1,
            },
            emphasis: {
                areaColor: '#3c95ff',
            }
        },
        data: outdata
    }]
};

return option;
}
;

render()
{
    return (
        < ReactECharts
    option = {this.getMapOption()
}
    style = {
    {
        width: '100%', height
    :
        '100%'
    }
}
    />
)
    ;
}
}
;