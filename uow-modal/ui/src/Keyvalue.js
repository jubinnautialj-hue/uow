import React from 'react';
import { Input, Icon, Row, Col, Button } from '@convertlab/c-design';
// import { connectComponent } from '../store/reduxUtility';
import { DIALOG_TYPE } from './constants';
import { dialog } from '@convertlab/ui-common';
const { InsertVariableDialog } = dialog;

class KeyValue extends React.Component {
    constructor(props) {
        super(props);
        this.state = {
            value: [['', '']],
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
        v[key][0] = e.target.value;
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

    // renderDialog(type, args = {}) {
    //   const { closeDialog, router } = this.props;
    //   args.router = router;
    //   const onClose = () => {
    //     if (args.onClose) {
    //       args.onClose();
    //     }
    //     closeDialog();
    //   };

    //   let DialogComp = Dialogs[type];
    //   switch (type) {
    //     case DIALOG_TYPE.DEFAULT:
    //       return this.renderDefaultDialog(args, onClose);
    //   }

    //   if (DialogComp) {
    //     return <DialogComp {...args} onClose={onClose} />;
    //   }
    // }

    addCustomerProp = key => () => {
        console.log(key, 'key')
        // const { showDialog } = this.props;
        // showDialog(DIALOG_TYPE.CUSTOMER_PROPS, {
        //   insert: text => {
        //     const v = this.state.value.slice(0);
        //     v[key][2] = text;
        //     this.onChange(v);
        //   },
        //   enabledTypes: ['event'],
        // });
        this.setState({ showInsertVarModal: true, currentKey: key });
    };

    render() {
        const { disabled } = this.props;
        const { value, showInsertVarModal, currentKey } = this.state;
        return (
            <div className="keyvalue">
                {value.map((e, i) => {
                    return (
                        <Row gutter={[20, 20]} type="flex" align="middle">
                            <Col span={5}>
                                <Input
                                    placeholder="键"
                                    key="key-{i}"
                                    value={e[0]}
                                    onChange={this.onChangeKey(i)}
                                    disabled={disabled || false}
                                />
                            </Col>
                            <Col span={1} style={{ textAlign: 'center' }}>
                                :
                            </Col>
                            <Col span={5} style={{ marginRight: '10px' }}>
                                <Input
                                    placeholder="值"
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
                                    {value.length > 1 && (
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