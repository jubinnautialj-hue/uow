import React from 'react';
import { Input, Icon, Row, Col, Button, Select } from '@convertlab/c-design';
import { dialog } from '@convertlab/ui-common';
import { USER_ATTR } from './constants';
const { InsertVariableDialog } = dialog;

class KeyValue extends React.Component {
    constructor(props) {
        super(props);
        this.state = {
            value: [['businessid', '']],
            showInsertVarModal: false,
            currentKey: 0
        };
    }

    componentDidMount() {
        this.setState({ value: this.props.value });
    }

    componentWillReceiveProps(nextProps) {
        if (nextProps.value != this.state.value) {
            this.setState({ value: nextProps.value });
        }
    }

    onRemoveItem = key => () => {
        let v = this.state.value.slice(0);
        v.splice(key, 1);
        this.onChange(v);
    };

    onAddItem = () => {
        const { value } = this.state;
        let v = value.slice(0);
        v.splice(value.length, 0, ['', '']);
        this.onChange(v);
    };

    onChangeKey = key => e => {
        let v = this.state.value.slice(0);
        v[key][0] = e;
        v[key][1] = '';
        this.onChange(v);
    };

    onChangeValue = key => e => {
        let v = this.state.value.slice(0);
        v[key][1] = e.target.value;
        v[key][2] = '';
        this.onChange(v);
    };

    onChange = v => {
        this.setState({ value: v });
        if (this.props.onChange && typeof this.props.onChange === 'function') {
            this.props.onChange(v);
        }
    };

    addCustomerProp = key => () => {
        this.setState({ showInsertVarModal: true, currentKey: key });
    };

    render() {
        const { disabled } = this.props;
        const { value, showInsertVarModal, currentKey } = this.state;
        const userAttrListOptions = USER_ATTR.map(item => <Option value={item} key={item}>{item}</Option>);
        const currentValue = value.filter(item => item[0] !== 'surveyId');
        return (
            <div className="keyvalue">
                {currentValue.map((e, i) => {
                    return (
                        <>
                        <Row gutter={[20, 20]} type="flex" align="middle">
                            <Col span={5}>
                                <Select
                                    placeholder="键"
                                    key="key-{i}"
                                    value={e[0]}
                                    onChange={this.onChangeKey(i)}
                                    disabled={disabled || e[0] === 'businessid' || false}
                                >
                                    {userAttrListOptions}
                                </Select>
                            </Col>
                            <Col span={1} style={{ textAlign: 'center' }}>
                                :
                            </Col>
                            <Col span={5} style={{ marginRight: '10px' }}>
                                <Input
                                    placeholder={e[0] === 'pushTimes' ? '请输入正整数' : '值'}
                                    key="value-{i}"
                                    value={`${e[2] ? e[1] + e[2] : e[1]}`}
                                    onChange={this.onChangeValue(i)}
                                    disabled={disabled || false}
                                    ref={node => (this[`editor${i}`] = node)}
                                />
                            </Col>
                            {!disabled && (
                                <Col span={4} push={1}>
                                    <Button
                                        tooltip="插入客户属性"
                                        icon="user"
                                        type="link"
                                        onClick={this.addCustomerProp(i)}
                                    ></Button>
                                    {value.length > 1 && i !== 0 && (
                                        <Button
                                            icon="delete"
                                            tooltip="删除"
                                            type="link"
                                            onClick={this.onRemoveItem(i)}
                                        />
                                    )}
                                </Col>
                            )}
                        </Row>
                        {i === 0 && (
                        <div>
                            提示：Business ID为必填项，请点击右侧icon关联Business ID相关信息
                        </div>
                        )
                        }
                    </>
                    );
                })}
                <Row>
                    <a onClick={this.onAddItem} disabled={disabled || false}>
                        <Icon type="plus-circle-o" style={{ marginRight: '10px' }} />
                        <span>添加附加信息</span>
                    </a>
                </Row>
                {showInsertVarModal && (
                    <InsertVariableDialog
                        enabledTypes={['customer', 'event', 'value_tag']}
                        insert={text => {
                            const v = this.state.value.slice(0);
                            v[currentKey][2] = text;
                            this.onChange(v);
                            this.setState({
                                showInsertVarModal: false,
                            })
                        }}
                        onClose={() =>
                            this.setState({
                                showInsertVarModal: false,
                            })
                        }
                    />
                )}
            </div>
        );
    }
}

export default KeyValue;