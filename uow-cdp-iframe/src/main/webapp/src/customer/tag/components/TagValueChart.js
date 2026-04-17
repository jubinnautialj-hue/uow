import * as React from 'react';
import echarts from 'echarts';
import { Empty, Icon } from "@convertlab/c-design";
import _ from 'lodash';

export default class BarChart extends React.Component {
  componentWillMount() {
    this.state = {
      loading: true,
    };
  }

  componentDidMount() {
    this.myChart = echarts.init(this.chart);
    if (this.props.option) {
      this.myChart.setOption(this.props.option);
    }
  }

  componentWillReceiveProps(nextProps) {
    if (nextProps.chartType !== this.props.chartType) {
      this.myChart.setOption(nextProps.option, true);
      this.myChart.resize();
      $(window).on('resize', _.debounce(() => {
        this.myChart.resize();
      }, 300));
    }
  }

  componentDidUpdate(prevProps, prevState) {
    this.myChart.resize();
    $(window).on('resize', _.debounce(() => {
      this.myChart.resize();
    }, 300));
  }

  render() {
    const { loading, option } = this.props;
    let showNodata = false;
    const style = {
      height: '400px',
      width: '100%',
    };
    console.log(option)
    if (option && option.series && option.series[0].data.length === 0) {
      showNodata = true;
    }
    return (
      <div style={showNodata ? {} : style}>
        {showNodata && <Empty image={<Icon.svg.empty />} />}
        <div
          ref={node => this.chart = node}
          style={{ height: showNodata ? '0' : '100%', width: '100%' }}
        />
      </div>
    );
  }
}
