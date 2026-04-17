/**
 * Created by hkk on 2020/05/22.
 */
import React, { Component } from 'react';
import { MainMenu, TitleBar, urls } from '@convertlab/ui-common';
import {
  Alert,
  message,
  Row,
  Col,
  Badge,
  Tooltip,
  Icon,
  Input,
  Spin,
  Button,
  Table,
  Select,
  Form,
  Divider,
  Tabs,
  Card,
  Radio,
  Layout

} from '@convertlab/c-design';
import './ExtTags.less';
import moment from 'moment';

var MetaService = require('@convertlab/ui-common').service.meta.meta;
var TagService = require('@convertlab/ui-common').service.user.tag;
const ERR_MAP = {
  401041: '未配置服务器信息',
  401042: ' 连接服务器失败，请检查配置',
  400002: '未找到标签客户对应关系文件，请检查您的目录',
  401035: '标签定义文件头校验失败，请检查',
  400003: '系统中已经存在了一个同名的非外部标签',
  401007: '所选标签已经在导入中或删除中请稍后再试',
  401045: ' 可创建的外部标签配额不足',
  401046: '标签定义文件中缺失对应的标签，请检查您的定义文件',
  401022: '未找到相应文件，请检查文件目录',
};



export default class ExtTags extends Component {
  constructor(props) {
    super(props);
    this.state = {
      tabValue: 'setting',
      accountType: 'sftp',
      identityOptions: [],
      identityType: '',
      okDisabled: false,
      loading: true,
      historyRecords: 0,
      historyList: [],
      fileRecords: 0,
      fileList: [],
      testLoading: false,
      startIdMap: {
        startId_0: '',
      },
    };
    this.startId = null;
  }

  componentDidMount() {
    const priorityEnable = true;
    const getIdentity = priorityEnable
      ? MetaService.identity.getIdentity
      : MetaService.identity.get;
    Promise.all([
      getIdentity(),
      TagService.getExternalSetting(),
      TagService.externalList(),
      TagService.externalHistoryList('', 50),
    ])
      .then(([identity, externalSetting, fileList, historyListRes]) => {
        const {
          accessKeyId,
          accessKeySecret,
          bucketName,
          endpoint,
          identityType,
          path,
          type,
          port,
          host,
          password,
          username,
        } = externalSetting;
        const { total: historyRecords, rows: historyList } = historyListRes;

        this.setState({
          identityOptions: priorityEnable ? identity : identity.rows,
          accessKeyId: username || accessKeyId,
          accessKeySecret: password || accessKeySecret,
          bucketName,
          endpoint,
          identityType,
          path,
          accountType: type || 'sftp',
          loading: false,
          fileRecords: fileList.error ? 0 : fileList.length,
          fileList: fileList.error ? [] : fileList,
          historyRecords,
          historyList,
          port,
          host,
        });
      })
      .catch((err) => {
        this.setState({ loading: false });
        message.error('数据获取失败');
      });
  }

  onTargetValueChange = (type, e) => this.setState({ [type]: e.target.value });

  onValueChange = (type, e) => this.setState({ [type]: e });
  onTestConnect = () => {
    const {
      accountType,
      identityType,
      endpoint,
      path,
      accessKeyId,
      accessKeySecret,
      bucketName,
      port,
      host,
    } = this.state;
    const data =
      accountType === 'sftp'
        ? {
          type: accountType,
          identityType,
          username: accessKeyId,
          password: accessKeySecret,
          port,
          host,
          path,
        }
        : {
          type: accountType,
          identityType,
          endpoint,
          accessKeyId,
          accessKeySecret,
          bucketName,
          path,
        };
    const errArr = Object.values(data);
    const err = errArr.includes(null) || errArr.includes(undefined) || errArr.includes('');
    if (err) return message.error('请完整设置选项');
    this.setState({ testLoading: true });
    TagService.testExternalConnect(data)
      .then((res) => {
        const { connect, message: msg, error } = res;
        if (connect) {
          message.success('连接成功');
        } else {
          message.error('连接失败，请检查您的配置');
        }
        this.setState({ testLoading: false });
      })
      .fail((err) => {
        this.setState({ testLoading: false });
        message.error('连接失败');
      });
  };
  onSave = () => {
    const {
      accountType,
      identityType,
      endpoint,
      path,
      accessKeyId,
      accessKeySecret,
      bucketName,
      port,
      host,
    } = this.state;
    const data =
      accountType === 'sftp'
        ? {
          type: accountType,
          identityType,
          username: accessKeyId,
          password: accessKeySecret,
          port,
          host,
          path,
        }
        : {
          type: accountType,
          identityType,
          endpoint,
          accessKeyId,
          accessKeySecret,
          bucketName,
          path,
        };
    const errArr = Object.values(data);
    const err = errArr.includes(null) || errArr.includes(undefined) || errArr.includes('');
    if (err) return message.error('请完整设置选项');
    this.setState({ okDisabled: true });
    TagService.setExternalSetting(data)
      .then((res) => {
        this.setState({ okDisabled: false });
        message.success('设置成功');
      })
      .fail((err) => {
        this.setState({ okDisabled: false });
        message.error('设置失败');
      });
  };
  getHistoryColumns = () => {
    const columns = [
      {
        title: '文件名称',
        dataIndex: 'fileName',
      },
      {
        title: '导入时间',
        dataIndex: 'dateCreated',
        render: (text) => <span>{moment(text).format('YYYY-MM-DD HH:mm:ss')}</span>,
      },
      {
        title: '导入状态',
        dataIndex: 'status',
        render: (status) => {
          const reason = {};
          switch (status) {
            case 'importing':
              reason.status = 'processing';
              reason.text = '导入中';
              break;
            case 'success':
              reason.status = 'success';
              reason.text = '导入成功';
              break;
            case 'failed':
              reason.status = 'error';
              reason.text = '导入失败';
              break;
          }
          return <Badge {...reason} />;
        },
      },
      {
        title: '导入结果',
        dataIndex: 'result',
        render: (text, record) => {
          const { totalNum, failedNum } = record;
          const success = totalNum || 0;
          const fail = failedNum || 0;
          const total = success + fail;
          return (
            <span className="history-result">
              表中共有
              <span className="history-result-total">{total}</span>
              条数据，
              <span className="history-result-success">{success}</span>
              条导入成功，
              <span className="history-result-failed">{fail}</span>
              条导入失败
            </span>
          );
        },
      },
      {
        title: '错误信息',
        dataIndex: 'errorMessage',
        render: (text, record) => {
          const { failedNum } = record;
          let errMsg;
          if (text) {
            if (record.status === 'failed') {
              errMsg = record.errorMessage;
            } else {
              const {
                nullIdentityCount = 0,
                valueFormatFailedCount = 0,
                valueTagButValueNull = 0,
                identityNotFoundCount = 0,
              } = JSON.parse(text);
              errMsg = (
                <div>
                  <div>身份缺失：{nullIdentityCount}</div>
                  <div>标签值校验失败：{valueFormatFailedCount}</div>
                  <div>值标签值缺失：{valueTagButValueNull}</div>
                  <div>身份值不存在或重复：{identityNotFoundCount}</div>
                </div>
              );
            }
          }
          return (
            <Tooltip
              placement="top"
              title={failedNum > 0 || record.status === 'failed' ? errMsg : ''}
            >
              <Button
                icon="question-circle"
                danger={record.status === 'failed'}
                disabled={failedNum === 0}
                size="small"
                type="link"
              />
            </Tooltip>
          );
        },
      },
    ];
    return columns;
  };

  onImport = (data) => {
    this.setState({ loading: true });
    TagService.externalImport(data)
      .then((res) => {
        if (!res.error) {
          message.success('操作成功');
        } else {
          const { fieldErrors = [], code } = res.error;
          const errMsg = fieldErrors.join(',') + ERR_MAP[code];
          message.error(errMsg || '操作失败');
        }
        this.setState({ loading: false });
      })
      .fail((err) => {
        this.setState({ loading: false });
        message.error('操作失败');
      });
  };

  reload = (record) => {
    const data = { tags: [record.tagName] };
    this.onImport(data);
  };

  reload = (record) => {
    const data = { tags: [record.tagName] };
    this.onImport(data);
  };
  getListColumns = () => {
    const columns = [
      {
        title: '标签名称',
        dataIndex: 'tagName',
      },
      {
        title: '所属目录',
        dataIndex: 'filePath',
      },
      {
        title: '导入状态',
        dataIndex: 'status',
        render: (status) => {
          const reason = {};
          switch (status) {
            case 'importing':
              reason.status = 'processing';
              reason.text = '导入中';
              break;
            case 'notImport':
              reason.status = 'error';
              reason.text = '未导入';
              break;
            case 'success':
              reason.status = 'success';
              reason.text = '导入成功';
              break;
            case 'failed':
              reason.status = 'error';
              reason.text = '导入失败';
              break;
          }
          return <Badge {...reason} />;
        },
      },
      {
        title: '操作',
        dataIndex: 'operator',
        render: (txt, record) => {
          return (
            <div>
              <Button
                tooltip='重新导入'
                icon='reload'
                onClick={() => this.reload(record)}
                disabled={record.status === 'importing'}
                type="link"
                size="small"
              />
            </div>
          );
        },
      },
    ];
    return columns;
  };
  onPageChange = (page, pageSize) => {
    const { historyList } = this.state;
    if (page <= Math.round(historyList.length / pageSize)) {
      return;
    }

    this.setState({ loading: true });
    TagService.externalHistoryList(this.startId, 50)
      .then((res) => {
        const { rows } = res;
        this.startId = rows[rows.length - 1]?.id;
        this.setState({
          historyList: historyList.concat(rows),
          loading: false,
        });
      })
      .fail((err) => {
        this.setState({ loading: false });
        message.error('数据获取失败');
      });
  };
  onReloadAll = () => {
    const data = { tags: [] };
    this.onImport(data);
  };

  onAccountTypeChange = (e) => {
    const accountType = e.target.value;
    TagService.getExternalSetting().then((res) => {
      const {
        accessKeyId,
        accessKeySecret,
        bucketName,
        endpoint,
        identityType,
        path,
        type,
        username,
        password,
      } = res;
      const obj =
        type === accountType
          ? {
            bucketName,
            endpoint,
            identityType,
            path,
            accessKeyId: username || accessKeyId,
            accessKeySecret: password || accessKeySecret,
          }
          : {
            accessKeyId: '',
            accessKeySecret: '',
            bucketName: '',
            endpoint: '',
            identityType: '',
            path: '',
          };
      this.setState({ accountType, ...obj });
    });
  };

  onTabChange = (e) => {
    const value = e;
    this.setState({ loading: true });
    if (value === 'fileList') {
      TagService.externalList().then((fileList) => {
        if (fileList.error) {
          this.setState({
            fileRecords: 0,
            fileList: [],
            tabValue: value,
            loading: false,
          });
          message.error(ERR_MAP[fileList.error.code] || '获取列表失败');
        } else {
          this.setState({
            fileRecords: fileList.length,
            fileList: fileList,
            tabValue: value,
            loading: false,
          });
        }
      });
    } else if (value === 'showHistory') {
      TagService.externalHistoryList('', 50).then((res) => {
        const { total, rows } = res;
        this.startId = rows[rows.length - 1]?.id;
        this.setState({
          historyRecords: total,
          historyList: rows,
          tabValue: value,
          loading: false,
        });
      });
    } else {
      this.setState({ tabValue: value, loading: false });
    }
  };

  render() {
    const {
      tabValue,
      accountType,
      identityOptions,
      identityType,
      endpoint,
      path,
      okDisabled,
      loading,
      historyRecords,
      historyList = [],
      fileRecords,
      fileList = [],
      accessKeyId,
      accessKeySecret,
      bucketName,
      testLoading,
      port,
      host,
    } = this.state;

    const getDate = moment(new Date().getTime()).format('YYYYMMDD');
    const actionButtons = tabValue === 'setting' ? [<Button onClick={() => (window.location.pathname = urls.customer_tag)}>
      取消</Button>,
    <Button primary onClick={this.onSave} disabled={okDisabled}>
      确定</Button>] : []
    return (
      <Layout>
        <Layout.Header>
          <MainMenu />
          {/* <TitleBar
              parentTitle={{ txt: `客户标签`, url: urls.customer_tag }}
              title={{ txt: '外部标签' }}
            /> */}
        </Layout.Header>
        <Layout.Content>
          <Tabs type="card" activeKey={tabValue} onChange={this.onTabChange} className="cl-tabs-page-level">
            <Tabs.TabPane key="setting" tab="外部标签入库设置">
              <Spin spinning={loading}>
                <Row gutter={[20, 20]}>
                  <Form layout="horizontal" className="ant-form-middle" labelCol={{ span: 4 }} wrapperCol={{ span: 20 }}>
                    <Col span={24}>
                      <Alert
                        message={
                          <span>
                          注：外部标签按以下格式上传到FTP或OSS上，系统将会存入文件自动入库，文件分为标签文件和标签定义文件。
                      </span>
                        }
                        type="warning" showIcon
                      />
                    </Col>
                    <Col span={24}>

                      <Card title="上传账户设置" actions={actionButtons}>


                        <Form.Item label="选择上传账户：">
                          <Radio.Group value={accountType} onChange={this.onAccountTypeChange}>
                            <Radio value="sftp">SFTP</Radio>
                            <Radio value="oss">OSS</Radio>
                          </Radio.Group>
                        </Form.Item>
                        <Form.Item label="用户名：">
                          <Input
                            type={'password'}
                            value={accessKeyId}
                            onChange={(e) => this.onTargetValueChange('accessKeyId', e)}
                          />
                        </Form.Item>
                        <Form.Item label="密码：">
                          <Input
                            type={'password'}
                            value={accessKeySecret}
                            onChange={(e) => this.onTargetValueChange('accessKeySecret', e)}
                          />
                        </Form.Item>
                        {accountType === 'sftp' && (
                          <Form.Item label={'服务器IP：'}>
                            <Input value={host} onChange={(e) => this.onTargetValueChange('host', e)} />
                          </Form.Item>
                        )}
                        {accountType === 'sftp' && (
                          <Form.Item label={'端口：'}>
                            <Input value={port} onChange={(e) => this.onTargetValueChange('port', e)} />
                          </Form.Item>
                        )}
                        {accountType === 'oss' && (
                          <Form.Item label="bucketName：">
                            <Input
                              value={bucketName}
                              onChange={(e) => this.onTargetValueChange('bucketName', e)}
                            />
                          </Form.Item>
                        )}
                        {accountType === 'oss' && (
                          <Form.Item label={'OSS endpoint：'}>
                            <Input
                              value={endpoint}
                              onChange={(e) => this.onTargetValueChange('endpoint', e)}
                            />
                          </Form.Item>
                        )}
                        <Form.Item label="path：">
                          <Input value={path} onChange={(e) => this.onTargetValueChange('path', e)} />
                        </Form.Item>
                        <Form.Item label=" ">
                          <Button onClick={this.onTestConnect} loading={testLoading}>
                            测试连接
                          </Button>
                        </Form.Item>

                        <Divider />
                        <h4 class="ant-typography cl-icon-text">上传文件设置</h4>
                        <Form.Item
                          label={
                            <span className={'cl-text-icon'}>
                            目录名称示例
                          <Tooltip
                            placement="top"
                            title={
                              '注：目录以当天日期命名，包含两个子目录：标签目录、标签定义目录。标签目录中把需要上传的标签名称作为一个tag目录的子目录处理，一个标签为一个子目录，然后在对应子目录中上传标签文件'
                            }
                          >
                              <Icon type="question-circle" />
                            </Tooltip>
                          </span>
                          }
                        >
                          <div>
                            {path || '/path/'}
                            {getDate}/tag/tagName
                          </div>
                          <div style={{ marginTop: '10px' }}>
                            {path || '/path/'}
                            {getDate}/tagDefinition
                          </div>
                        </Form.Item>
                        <Form.Item label="文件入库">
                        <span>
                          手动调用API触发系统去读取文件。
                        <a
                          href={'https://api-docs.convertlab.com/api/tag/#api_9'}
                          target={'_blank'}
                        >
                            参见API
                        </a>
                        </span>
                        </Form.Item>
                        <Form.Item label="文件中客户身份类型：">
                          <Select
                            style={{ width: 200 }}
                            value={identityType}
                            onChange={(e) => this.onValueChange('identityType', e)}
                          >
                            {identityOptions.map(item =>
                              <Select.Option key={item.priority} value={item.name}>{item.label}</Select.Option>
                            )}
                          </Select>
                        </Form.Item>
                        <Form.Item
                          label={
                            <span className={'cl-text-icon'}>
                            文件示例
                          <Tooltip
                            placement="top"
                            title={
                              '注：一个标签创建一个标签文件，且文件名为该标签的名称，标签定义文件包含上传的所有标签的定义。值标签支持文本、数值、日期、日期时间类型，需传时间戳。'
                            }
                          >
                              <Icon type="question-circle" />
                            </Tooltip>
                          </span>
                          }
                        >
                          <Button target={'_blank'} href = '/resources/external_tag.zip'>
                            参考示例模版
                          </Button>
                        </Form.Item>
                      </Card>
                    </Col>
                  </Form>
                </Row>
              </Spin>
            </Tabs.TabPane>
            <Tabs.TabPane key="fileList" tab="目录文件列表">
              <Spin spinning={loading}>
                <Table
                  columns={this.getListColumns()}
                  dataSource={fileList}
                  pagination={{
                    showTotal: () => <span>共{fileRecords || 0}条数据</span>,
                    total: fileRecords,
                  }}
                  title="文件列表"
                  tableActions={
                    [
                      <Button
                        type="link"
                        icon="import"
                        onClick={this.onReloadAll}
                        disabled={fileList.find((f) => f.status === 'importing')}
                      >
                        全部重新导入
                      </Button>
                    ]
                  }
                />
              </Spin>
            </Tabs.TabPane>
            <Tabs.TabPane key="showHistory" tab="导入历史记录">
              <Spin spinning={loading}>
                <Table
                  columns={this.getHistoryColumns()}
                  dataSource={historyList}
                  pagination={{
                    total: historyRecords || 0,
                    showTotal: () => <span>共{historyRecords || 0}条数据</span>,
                    onChange: this.onPageChange,
                  }}
                  title="历史记录"
                />
              </Spin>
            </Tabs.TabPane>
          </Tabs>
        </Layout.Content>
      </Layout>

    );
  }
}


