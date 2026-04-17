import { Alert, Checkbox, Form, Input, message, Row, Spin, Typography } from '@convertlab/c-design';
import { service, util } from '@convertlab/ui-common';
import { Modal } from '@convertlab/uilib';
import React, { Component } from 'react';
const ListService = service.meta.list;
const { GOODS_DISPLAY } = util;

const { Paragraph, Text, Title } = Typography;
const DISCLAIMER_DOC = {
  title: '您当前正在进行删除客户操作，确认删除后，根据筛选条件筛选的客户的以下数据将被物理删除：',
  items: [
    '客户所有属性数据，包括系统属性和自定义属性',
    '客户所在群组数据',
    '客户的标签数据',
    '客户内容标签数据',
    '客户的身份数据',
    '客户的事件数据',
    '客户的阶段和评分数据',
    '客户的订单数据',
    `客户关联的任务、收货地址和${GOODS_DISPLAY.name}数据`,
  ],
  content:
    '数据一经删除便不可恢复，请务必谨慎操作，删除的后果请自行承担，因Convertlab不具备您数据的所有权，因此不承担任何数据恢复、数据完整备份留存的义务，账户到期后您的数据导出仅以系统内您账户有效数据为准。',
  agree: '我已仔细阅读并同意该声明',
};

const DELETE_DOC = {
  agreeWarning: '您已同意【批量删除操作声明】，确认删除后客户相关数据将被物理删除，请悉知！',
  reasonPlaceholder: '请如实填写，至少10个字符',
  tooManyDataWarning: '抱歉，超过10万客户不允许直接批量删除！',
};

class Disclaimer extends Component {
  componentWillMount() {
    this.state = {
      checked: false,
      countDown: 15,
    };
  }

  componentDidMount() {
    this.countDown();
  }

  componentWillUnmount() {
    clearTimeout(this.timer);
  }

  countDown = () => {
    clearTimeout(this.timer);
    const { countDown } = this.state;
    if (countDown > 0) {
      this.timer = setTimeout(() => {
        this.setState(
          {
            countDown: countDown - 1,
          },
          this.countDown
        );
      }, 1000);
    }
  };

  onCheckedChange = (e) => this.setState({ checked: e.target.checked });

  render() {
    const { onClose, onConfirm } = this.props;
    const { checked, countDown } = this.state;

    const { items, title, content } = DISCLAIMER_DOC;
    return (
      <Modal
        title="批量删除操作声明"
        onOk={onConfirm}
        okDisabled={!checked}
        onCancel={onClose}
        okText="下一步"
        cancelText="取消"
        leftButtons={
          countDown && (
            <Paragraph type="secondary">
              请认真阅读，<Text type="warning">{countDown}秒</Text>后进行后续操作
            </Paragraph>
          )
        }
      >
        <Text>{title}</Text>
        <Paragraph>
          <ul>
            {items.map((doc, i) => (
              <li key={i}>{doc}</li>
            ))}
          </ul>
        </Paragraph>
        <Paragraph>{content}</Paragraph>
        <Row type="flex" justify="center">
          <Checkbox checked={checked} onChange={this.onCheckedChange} disabled={countDown > 0}>
            {DISCLAIMER_DOC.agree}
          </Checkbox>
        </Row>
      </Modal>
    );
  }
}

class BatchDeleteDialog extends Component {
  constructor(props) {
    super(props);

    this.state = {
      reason: '',
      loading: !!props.onSearch,
    };
  }

  componentDidMount() {
    const { onSearch } = this.props;
    if (onSearch) {
      onSearch(() => {
        this.setState({
          loading: false,
        });
      });
    }
  }

  componentWillUnmount() {
    clearTimeout(this.timer);
  }

  updateReason = (e) => this.setState({ reason: e.target.value });

  pollingTask = (id) => {
    ListService.getBatchTask(id).then((json) => {
      if (json.status === 'finished') {
      } else if (json.status === 'failed') {
        message.error('执行批量删除任务失败!');
      } else {
        this.timer = setTimeout(() => {
          this.pollingTask(id);
        }, 5000);
      }
    });
  };

  confirm = () => {
    const { total, criteria, group } = this.props;
    const { reason } = this.state;
    if (total === 0) {
      message.error('没有客户数据可删除！');
      return true;
    }
    if (!reason || !reason.trim()) {
      message.error('理由为空不允许删除！');
      return true;
    }
    let data = {
      taskType: 'del_customers',
      taskDef: '{}',
      remark: reason,
    };
    if (criteria) {
      data.criteria = criteria;
    } else {
      data.listId = group.id;
    }
    ListService.createBatchTask(data).then((json) => {
      message.success('成功启动删除任务，完全删除这些客户可能需要一段时间。');
      this.pollingTask(json.id);
      this.props.onClose();
    });
    return true;
  };

  render() {
    const { total, onClose } = this.props;
    const { reason, loading } = this.state;

    const tooManyCustomers = total > 10 * 10000;
    return (
      <Modal
        title="批量删除客户"
        onOk={this.confirm}
        okDisabled={loading || !reason || reason.length < 10 || tooManyCustomers}
        onCancel={onClose}
        okText="确定"
        cancelText="取消"
      >
        {tooManyCustomers && (
          <Alert message={DELETE_DOC.tooManyDataWarning} type="error" showIcon />
        )}
        <Row>
          <Alert message={DELETE_DOC.agreeWarning} type="warning" showIcon />
        </Row>
        <Form wrapperCol={{ span: 20 }} labelCol={{ span: 4 }}>
          <Form.Item label="客户人数">{loading ? <Spin /> : total}</Form.Item>
          <Form.Item label="删除理由">
            <Input
              onChange={this.updateReason}
              value={reason}
              placeholder={DELETE_DOC.reasonPlaceholder}
            />
          </Form.Item>
        </Form>
      </Modal>
    );
  }
}

export default class BatchDelete extends Component {
  componentWillMount() {
    this.state = {
      showDisclaimer: true,
    };
  }

  hideDisclaimer = () => {
    this.setState({ showDisclaimer: false });
    return true;
  };

  render() {
    const { onClose } = this.props;
    const { showDisclaimer } = this.state;

    return showDisclaimer ? (
      <Disclaimer onClose={onClose} onConfirm={this.hideDisclaimer} />
    ) : (
      <BatchDeleteDialog {...this.props} />
    );
  }
}
