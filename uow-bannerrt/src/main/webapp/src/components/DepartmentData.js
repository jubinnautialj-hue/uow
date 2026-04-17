import {SendOutlined, UserOutlined} from '@ant-design/icons';
import React from 'react';
import {numbChange} from '../util/MathHelper';
import Departments from '../mock/departments';
import DashboardService from '../services/DashboardService';
import './DepartmentData.less';
import China2DMap from './China2DMap';
import {VISUAL_MAP_MAX} from '../constants/index';

export default class DepartmentData extends React.Component {
    constructor(props) {
        super(props);
        this.state = {
            mapData: []
        };
    }

    componentDidMount() {
        DashboardService.getCampaignMap().then((res) = > {
            this.setState({mapData: res.data['area']});
    })
    }

    compare = (value) =
> {
    return(m, n)

=> {
    return
    n
    [value]
-
    m
    [value];
}
}
render()
{
    const {mapData} = this.state;
    const topFiveProvince = mapData.filter(item = > item.c0
).
    sort(this.compare('customer_customer_sum')).slice(0, 5);
    const visualMapMax = topFiveProvince[0]
?.
    customer_customer_sum;
    return (
        < div
    className = "block department-data" >
        < div
    className = "title" > Coverage
    Distribution < /div>
    < div
    className = "department-data-content" >
        < div
    className = "department-data-map" >
        < China2DMap
    data = {mapData}
    visualMapMax = {visualMapMax || VISUAL_MAP_MAX
}
    />
    < /div>
    < div
    className = "department-data-description" >
        < div
    className = "department-data-description-title" >
        Coverage
    distribution
    top
    5
    < /div>
    < div
    className = "department-data-description-main" >
        {topFiveProvince.map((item, index) = > {
            return(
        < div
    className = "department-data-description-content"
    key = {index} >
        < span
    className = "department-data-description-rank" > {index+1} < /span>
        < span
    className = "department-data-description-name" > {item.c0
}<
    /span>
    < /div>
)
})
}
<
    /div>
    < /div>
    < /div>
    < /div>
)
    ;
}
}
;