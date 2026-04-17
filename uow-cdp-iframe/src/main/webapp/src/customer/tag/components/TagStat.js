import React, { Component } from 'react';
import _ from 'lodash';
import moment from 'moment';
import { message, Row, Col, Icon ,Card ,Button } from '@convertlab/c-design';

var TagService = require('@convertlab/ui-common').service.user.tag;
import 'echarts/theme/macarons';
import echarts from 'echarts';
import './TagStat.less';

export default class TagStat extends Component {
  componentWillMount() {
    this.state = {
      tags: this.props.tags || [],
    };
  }

  componentDidMount() {
    this.chart = echarts.init(this.line, 'macarons');
    this.chart.setOption(this.getChartOption(), true);
  }

  componentWillReceiveProps(nextProps) {
    this.setState({ tags: nextProps.tags });
  }

  componentDidUpdate(preProps) {
    this.chart.setOption(this.getChartOption(), true);
  }

  getChartOption = () => {
    const tags = this.state.tags;
    const legend = [],
      data = [];
    if (tags.length > 0) {
      let rows = _.reverse(_.sortBy(tags, 'count'));
      if (rows.length > 10) {
        rows = rows.slice(0, 10);
      }
      rows.map((x) => {
        legend.push(x.label);
        data.push(x.count);
      });
    }
    return {
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'line',
        },
      },
      grid: {
        top: '10%',
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true,
      },
      xAxis: [
        {
          type: 'category',
          data: legend,
          axisTick: {
            alignWithLabel: true,
          },
        },
      ],
      yAxis: [
        {
          type: 'value',
        },
      ],
      series: [
        {
          name: '标记人数',
          type: 'bar',
          barWidth: '25px',
          data: data,
          label: {
            normal: {
              show: true,
              position: 'top',
            },
          },
          itemStyle: {
            normal: {
              color: '#3b95ff',
            },
          },
        },
      ],
    };
  };

  exportData = () => {
    const selected_dimension = this.props.selected_dimension;
    const queryData = {
      page: 1,
      rows: 9999,
      dimension: selected_dimension.dimensionKey === 'all' ? '' : selected_dimension.dimensionKey,
      type: false,
    };
    TagService.query(queryData).then((res) => {
      if (res.rows.length == 0) {
        return message.warn('没有数据可以导出');
      }
      const dynamicTagsId = [];
      const staticTagsId = [];
      res.rows.map((item) => {
        if (item.category === 'static_tag') {
          staticTagsId.push(item.idStr);
        } else {
          dynamicTagsId.push(item.idStr);
        }
      });
      const promiseList = [];
      for (let i = 0; i < dynamicTagsId.length / 500; i++) {
        promiseList.push(
          TagService.getCustomerCountByTags(dynamicTagsId.slice(500 * i, 500 * (i + 1)), 'dynamic')
        );
      }
      for (let i = 0; i < staticTagsId.length / 500; i++) {
        promiseList.push(
          TagService.getCustomerCountByTags(staticTagsId.slice(500 * i, 500 * (i + 1)), 'static')
        );
      }
      Promise.all(promiseList).then((total) => {
        const counts = {};
        total.forEach((t) => {
          Object.assign(counts, t);
        });
        res.rows.forEach((x) => {
          if (counts[x.idStr]) {
            x.count = counts[x.idStr];
          }
        });
        const fileName = selected_dimension.name + '_' + moment().format('YYYY-MM-DD') + '.csv';
        const datas = _.reverse(_.sortBy(res.rows, 'count'));
        const rows = ['标签ID,标签名称,标记人数'];
        datas.map((x) => {
          rows.push(`${x.idStr},${x.name},${x.count || 0}`);
        });
        const str = encodeURIComponent(rows.join('\n'));
        const link = document.getElementById('downloadLink');
        setTimeout(() => {
          link.href = 'data:text/csv;charset=utf-8,\uFEFF' + str;
          link.download = fileName;
          link.click();
        }, 200);
      });
    });
  };

  render() {
    const tags = this.state.tags;

    return (

      <Card extra={
              <Button type="link" icon="download" onClick={this.exportData}>
                下载详细统计
              </Button>
      }>
        <Row type="flex" justify="space-between" align="middle">
          <Col>{tags.length > 20 && <div>只显示Top10的数据，更多数据请导出表格查看。</div>}</Col>
        </Row>
        <Row>
          <div ref={(node) => (this.line = node)} style={{ height: '250px', width: '100%' }} />
        </Row>
        <a id="downloadLink" />
      </Card>

    );
  }
}
