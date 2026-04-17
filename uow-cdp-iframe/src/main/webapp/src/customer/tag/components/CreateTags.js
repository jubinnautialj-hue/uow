import React, { Component } from 'react';
import { connect } from 'react-redux';
import { Button, Input, Icon, message, Alert, Row, Form, Tabs, Upload, Col } from '@convertlab/c-design';
const TextArea = Input.TextArea;
import { Modal } from '@convertlab/uilib';
import { refreshTags } from '../reducers/actions';
var TagService = require('@convertlab/ui-common').service.user.tag;
const nameReg = /^[^!\@\$#%^&*+|/\\{}\[\]:;?<>`\'\"\=,]+$/;

class CreateTags extends Component {
  componentWillMount() {
    this.state = {
      type: 'hand', //hand or excel
      value: '',
      file: null,
      fileId: null,
      fileList: [],
      okDisabled: false,
    };
  }

  onSave = () => {
    const { type, value, fileId } = this.state;
    let data = {
      type: type,
      category: 'static_tag',
    };
    if (type === 'hand') {
      if (!value) {
        return message.error('请先输入标签名称！');
      }
      const tags = value.split('\n');
      for (let i = 0; i < tags.length; i++) {
        if (!nameReg.test(tags[i])) {
          return message.warn('标签名称存在特殊符号');
        }
      }
      data.tags = tags;
    } else {
      if (!fileId) {
        return message.error('请先上传Excel文件！');
      }
      data.fileId = fileId;
    }
    const dimension = this.props.selected_dimension;
    if (
      dimension &&
      dimension.dimensionKey &&
      dimension.dimensionKey !== 'all' &&
      dimension.dimensionKey !== 'NA'
    ) {
      data.dimension = dimension.dimensionKey;
    }
    this.setState({ okDisabled: true });
    TagService.batchAddTags(data)
      .then((res) => {
        if (res.error) {
          message.warn(res.error.message);
          this.setState({ okDisabled: false });
        } else {
          let msg = `成功创建 ${res.success.length} 个客户标签`;
          if (res.exists.length > 0) {
            msg += `，标签：`;
            for (let i = 0; i < res.exists.length; i++) {
              msg += `${res.exists[i]}、`;
            }
            msg += `已经存在`;
          }
          message.success(msg, 5);
          this.setState({ okDisabled: false });
          this.props.refreshTags();
          this.props.onCancel();
        }
      })
      .fail(() => {
        this.setState({ okDisabled: false });
      });
    return true;
  };

  changeType = (e) => this.setState({ type: e });

  changeValue = (e) => this.setState({ value: e.target.value });

  onChangeFile = (info) => {
    const {
      file: { status, response },
      fileList,
    } = info;
    console.log(info)
    if (status === 'done') {
      this.setState({ fileId: response.id });
    } else if (status === 'removed') {
      this.setState({ fileId: null });
    }
    this.setState({ fileList, file: info.file });
  };

  beforeUpload = (file) => {
    const isLt15M = file.size / 1024 / 1024 <= 5;
    if (!isLt15M) {
      message.error('上传的文件不能大于5M');
      return false;
    }
    return true;
  };

  render() {
    const { okDisabled, type, value, fileList, file } = this.state;
    return (
      <Modal
        title="新建静态标签"
        okDisabled={okDisabled}
        okText="确定"
        onOk={this.onSave}
        cancelText="取消"
        onCancel={this.props.onCancel}
        width={480}
        maskClosable={false}
        bodyStyle={{ padding: 0 }}
        closable={true}
      >
        <Form>
          <Tabs type="card" onChange={this.changeType} value={type} className="cl-tabs-page-level">
            <Tabs.TabPane key="hand" tab="手工输入">
              <TextArea
                value={value}
                onChange={this.changeValue}
                rows={5}
                placeholder={'多个标签用换行分隔'}
              />
            </Tabs.TabPane>
            <Tabs.TabPane key="excel" tab="Excel上传">
              <Col span={24}>
                <Alert
                  message="注：文件中不要有标题行，且标签名称不能包含特殊字符。"
                  type="warning"
                  showIcon
                />
              </Col>
              <Form.Item>
                <Row gutter={[20, 20]} type="flex" align="middle">
                  <Upload
                    name="file"
                    accept=".xlsx"
                    action="/file/upload"
                    beforeUpload={this.beforeUpload}
                    onChange={this.onChangeFile}
                    multiple={false}
                    fileList={fileList.length ? [file] : []}
                  >
                    <Col span={12}>
                      <Button >
                        <Icon type="upload" />
                        {fileList.length ? "重新上传" : "上传文件"}
                      </Button>
                    </Col>
                  </Upload>
                  <Col span={fileList.length ? 24 : 12}>
                    <a target="_blank" href="/resources/import_customer_tag_template.xlsx">
                      下载文件模版
                    </a>
                  </Col>
                </Row>
              </Form.Item >
            </Tabs.TabPane>
          </Tabs>
        </Form>
      </Modal>
    );
  }
}

function mapStateToProps(state) {
  const { selected_dimension, all_tags, tags, selected_tags } = state;
  return {
    selected_dimension,
    all_tags,
    tags,
    selected_tags,
  };
}

const mapDispatchToProps = (dispatch, ownProps) => {
  return {
    refreshTags: () => {
      dispatch(refreshTags());
    },
  };
};

export default connect(mapStateToProps, mapDispatchToProps)(CreateTags);
