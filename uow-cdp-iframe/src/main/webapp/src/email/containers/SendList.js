/**
 * Created by huangling on 3/7/2017.
 */

import { Table, Layout } from '@convertlab/c-design';
import _ from 'lodash';
import React, { Component } from 'react';
import { connect } from 'react-redux';
import { formatReport, getReports, queryMassSendList, queryTemplatesByIds } from '../actions/email';
import { sendColumns } from '../constants/columns';
import { CHANNELS_MAP, SET_PREVIEW } from '../constants/index';

class SendList extends Component {
  componentWillMount() {
    this.state = {
      records: 0,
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

  updateData = (page, pageSize, query) => {
    if (typeof page != 'number') {
      page = undefined;
    }

    if (typeof pageSize != 'number') {
      pageSize = undefined;
    }

    query = query || this.state.query;
    this.setState({ loading: true, query });

    let data;
    queryMassSendList(page, pageSize, query)
      .then((result) => {
        data = result;
        return _.uniqBy(data.rows, 'template')
          .map((r) => r.template)
          .join(',');
      })
      .then(queryTemplatesByIds)
      .then((templates) => {
        const ids = data.rows.map((x) => x.id);

        getReports(ids)
          .always((reports = {}) => {
            const { groups } = this.props;

            const list = data.rows
              .map((record) => {
                const template = templates.rows.find((x) => x.id === record.template);
                if (template) {
                  const group = groups.find((g) => g.id === record.listId) || {};
                  record.groupName = group.name;

                  formatReport(record, reports);
                  record.name = template.name;
                  record.templateId = template.id;
                  record.templateStatus = template.status;
                  record.template = template;
                  const channel = CHANNELS_MAP[template.channelId];
                  if (channel) {
                    record.domain = channel.domainName;
                  }
                  return record;
                }
              })
              .filter((r) => r);
            this.setState({ records: data.records, list });
          })
          .always(() => {
            this.setState({ loading: false });
          });
      });
  };

  getColumns = () => {
    return sendColumns.map((column) => {
      if (column.dataIndex === 'name') {
        return {
          ...column,
          render: (name, email) => (
            <div>
              <a
                onClick={() => {
                  this.props.router.push(`sendPreview`);
                  this.props.setPreview(email);
                }}
              >
                {name}
              </a>
              {email.templateStatus == 'deleted' && (
                <span>
                  (<span style={{ color: 'red' }}>已删除</span>)
                </span>
              )}
            </div>
          ),
        };
      }

      return column;
    });

    // return sendColumns.concat({
    //     title: '操作',
    //     key: 'action',
    //     className: 'width10em',
    //     render: (text, record) => <IconButton
    //         icon="download"
    //         text="下载发送明细"
    //         href={'/file/download/' + record.attachmentId}
    //         disabled={record.status !== 'finished'}
    //     />
    // });
  };

  render() {
    const { records, loading, list } = this.state;
    return (
      <Layout.Content>
        <Table
          title="群发记录"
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

const mapDispatchProps = (dispatch) => ({
  setPreview: (email) => dispatch({ type: SET_PREVIEW, email }),
});

export default connect(mapStateToProps, mapDispatchProps)(SendList);
