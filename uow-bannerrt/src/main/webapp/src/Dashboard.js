import React, {useEffect} from 'react';
import GridLayout, {Responsive, WidthProvider} from 'react-grid-layout';
import UserOperation from './components/UserOperation';
import ActivityData from './components/ActivityData';
import DepartmentData from './components/DepartmentData';
import AreaData from './components/AreaData';
import CampaignData from './components/CampaignData';
import DashboardService from './services/DashboardService';
import './Dashboard.less';

function Dashboard(props) {
    const router = props.router;
    const ResponsiveGridLayout = WidthProvider(Responsive);
    const layouts = [
        {i: 'UserOperation', x: 0, y: 0, w: 12, h: 13, minW: 9, minH: 13, maxH: 13},
        // {i: 'cityRank', x: 0, y: 10, w: 3, h: 9, minW: 3, minH: 3},
        // {i: 'chinaMap', x: 4, y: 10, w: 9, h: 9, minW: 9, minH: 9},
        // {i: 'storeAnalysis', x: 0, y: 16, w: 12, h: 9, minW: 6, minH: 6},
        // {i: 'categoryAnalysis', x: 0, y: 22, w: 12, h: 6, minW: 6, minH: 6},
        // {i: 'dayTrendStore', x: 0, y: 28, w: 12, h: 9, minW: 3, minH: 3},
        // {i: 'dayTrendCategory', x: 0, y: 28, w: 12, h: 9, minW: 3, minH: 3},
        {i: 'activityData', x: 0, y: 34, w: 4, h: 8, minW: 4, minH: 8},
        {i: 'departmentData', x: 0, y: 44, w: 4, h: 15, minW: 4, minH: 15, maxH: 18},
        {i: 'areaData', x: 4, y: 34, w: 8, h: 23, minW: 8, minH: 23, maxH: 26},
        {i: 'campaignData', x: 0, y: 52, w: 12, h: 12, minW: 12, minH: 12}
    ];

    return (
        < div
    className = "db-main" >
        < ResponsiveGridLayout
    className = "layout"
    // layouts={lg: 12, md: 10, sm: 6, xs: 4, xxs: 2}
    layouts = {
    {
        lg: layouts
    }
}
    cols = {12}
    cols = {
    {
        lg: 12, md
    :
        12, sm
    :
        6, xs
    :
        4, xxs
    :
        2
    }
}
    rowHeight = {30}
    margin = {
    {
        lg: [20, 20], md
    :
        [20, 20], sm
    :
        [10, 10], xs
    :
        [5, 5]
    }
}
    containerPadding = {[35, 20
]
}
>
<
    div
    className = "block"
    key = "UserOperation" >
        < UserOperation
    router = {router}
    />
    < /div>
    < div
    className = "block"
    key = "activityData" >
        < ActivityData / >
        < /div>
        < div
    className = "block"
    key = "departmentData" >
        < DepartmentData / >
        < /div>
        < div
    className = "block"
    key = "areaData" >
        < AreaData / >
        < /div>
        < div
    className = "block"
    key = "campaignData" >
        < CampaignData / >
        < /div>
        < /ResponsiveGridLayout>
        < /div>
)
    ;
}

export default Dashboard;
