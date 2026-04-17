import { Form, Row, Col, Select} from 'antd';
import './CampaignForm.less';

class AdvancedSearchForm extends React.Component {
  state = {
  };


  handleSearch = e => {
    e.preventDefault();
    this.props.form.validateFields((err, values) => {
      console.log('Received values of form: ', values);
    });
  };

  render() {
    const { className } = this.props;
    const { getFieldDecorator } = this.props.form;
    return (
      <Form className={`ant-advanced-search-form ${className}`} onSubmit={this.handleSearch}>
        <Row gutter={24}>
            <Col span={12}>
                <Form.Item label={`Campaign Properties`}>
                    {getFieldDecorator(`field`, {
                    rules: [
                        {
                            message: 'Input something!',
                        },
                    ],
                    })(<Select placeholder="placeholder" />)}
                </Form.Item>
            </Col>
            <Col span={12}>
                <Form.Item label="Channel:">
                    {getFieldDecorator(`field`, {
                    rules: [
                        {
                            message: 'Input something!',
                        },
                    ],
                    })(<Select placeholder="placeholder" />)}
                </Form.Item>
            </Col>
            {/* <Col span={6}>
                <Form.Item label="Campaign Properties:">
                    {getFieldDecorator(`field`, {
                    rules: [
                        {
                            message: 'Input something!',
                        },
                    ],
                    })(<Select placeholder="placeholder" />)}
                </Form.Item>
            </Col>
            <Col span={6}>
                <Form.Item label="Channel:">
                    {getFieldDecorator(`field`, {
                    rules: [
                        {
                            message: 'Input something!',
                        },
                    ],
                    })(<Select placeholder="placeholder" />)}
                </Form.Item>
            </Col> */}
            <Col span={12}>
                <Form.Item label="Campaign Name:">
                    {getFieldDecorator(`field`, {
                    rules: [
                        {
                            message: 'Input something!',
                        },
                    ],
                    })(<Select placeholder="placeholder" />)}
                </Form.Item>
            </Col>
            <Col span={12}>
                <Form.Item label="Interaction Type:">
                    {getFieldDecorator(`field`, {
                    rules: [
                        {
                            message: 'Input something!',
                        },
                    ],
                    })(<Select placeholder="placeholder" />)}
                </Form.Item>
            </Col>
            {/* <Col span={6}>
                <Form.Item label="Campaign Name:">
                    {getFieldDecorator(`field`, {
                    rules: [
                        {
                            message: 'Input something!',
                        },
                    ],
                    })(<Select placeholder="placeholder" />)}
                </Form.Item>
            </Col>
            <Col span={6}>
                <Form.Item label="Interaction Type:">
                    {getFieldDecorator(`field`, {
                    rules: [
                        {
                            message: 'Input something!',
                        },
                    ],
                    })(<Select placeholder="placeholder" />)}
                </Form.Item>
            </Col> */}
        </Row>
      </Form>
    );
  }
}

const WrappedAdvancedSearchForm = Form.create({ name: 'advanced_search' })(AdvancedSearchForm);

export default WrappedAdvancedSearchForm;