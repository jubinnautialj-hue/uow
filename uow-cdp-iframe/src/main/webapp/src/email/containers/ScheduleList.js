/**
 * Created by huangling on 3/7/2017.
 */

import { Table, Layout } from '@convertlab/c-design';
import _ from 'lodash';
import React from 'react';
import { connect } from 'react-redux';
import { queryScheduleList, queryTemplatesByIds, removeMassSend } from '../actions/email';
import { scheduleColumns } from '../constants/columns';
import { CHANNELS_MAP } from '../constants/index';

class ScheduleList extends React.Component {
  componentWillMount() {
    this.state = {
      records: [],
      list: [],
    };
  }

  componentDidMount() {
    this.updateData();
  }

  componentWillReceiveProps(nextProps) {
    if (nextProps.groups.length > 0 && this.props.groups.length == 0) {
      const list = this.state.list.map((ms) => {
        const group = nextProps.groups.find((g) => g.id === ms.listId) || {};
        ms.groupName = group.name;
        return ms;
      });
      this.setState(list);
    }
  }

  updateData = async (page, pageSize) => {
    if (typeof page != 'number') {
      page = undefined;
    }

    if (typeof pageSize != 'number') {
      pageSize = undefined;
    }

    this.setState({ loading: true });
    try {
      const data = await queryScheduleList(page, pageSize);

      const ids = _.uniqBy(data.rows, 'template')
        .map((x) => x.template)
        .join(',');
      const templates = await queryTemplatesByIds(ids);
      const { groups } = this.props;
      const list = data.rows
        .map((record) => {
          const template = templates.rows.find((x) => x.id === record.template);
          if (template) {
            record.name = template.name;
            record.templateId = template.id;
            const channel = CHANNELS_MAP[template.channelId];
            if (channel) {
              record.domain = channel.domainName;
            }

            const group = groups.find((g) => g.id === record.listId) || {};
            record.groupName = group.name;

            return record;
          }
        })
        .filter((a) => a);

      this.setState({ records: data.records, list });
    } catch (e) {}
    this.setState({ loading: false });
  };

  getColumns = () => {
    const { rights } = this.props;
    return !rights.sendable
      ? scheduleColumns
      : scheduleColumns.concat({
          title: '操作',
          key: 'action',
          className: 'width10em',
          render: (text, record) => {
            const buttons = [];
            buttons.push({
              icon: 'close',
              danger: true,
              text: '取消定时',
              noIcon: true,
              popUp: {
                title: '确定取消该定时群发吗?',
                onConfirm: () => removeMassSend(record.id).then(this.updateData),
              },
            });

            return <Table.TableButton buttons={buttons} />;
          },
        });
  };

  render() {
    const { list, records, loading } = this.state;

    return (
      <Layout.Content>
        <Table
          title="计划中的定时群发"
          loading={loading}
          pagination={{ total: records, onChange: this.updateData }}
          columns={this.getColumns()}
          dataSource={list}
        />
      </Layout.Content>
    );
  }
}

const mapStateToProps = (state) => ({
  groups: state.groups,
});

export default connect(mapStateToProps)(ScheduleList);
