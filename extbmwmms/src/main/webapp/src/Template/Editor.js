import React, { Component } from 'react';
import { Layout, Modal, Row, Popconfirm, Button, Divider, message } from '@convertlab/c-design';
import SideBar from './SideBar';
import Canvas from './Canvas';
import Context from "./Context";
import TemplateService from "./TemplateService";

function CheckConfirmButton({ onConfirm, isValidToConfirm, placement, title, ...restProps }) {
    const [visible, setVisible] = useState(false);

    function onClick() {
        if (!isValidToConfirm()) {
            setVisible(true);
        } else {
            onConfirm();
        }
    }

    return (
        <Popconfirm
            placement={placement}
            visible={visible}
            onConfirm={onConfirm}
            onCancel={() => setVisible(false)}
            title={title}
        >
            <Button onClick={onClick} {...restProps} />
        </Popconfirm>
    );
}

function ComplexButton({ button }) {
    if (React.isValidElement(button)) {
        return button;
    } else {
        const { label, popUp, onClick, ...props } = button;
        if (popUp) {
            const { title, onConfirm = onClick, isValid, ...popUpProps } = popUp;

            if (isValid) {
                return (
                    <CheckConfirmButton
                        title={title}
                        onConfirm={onConfirm}
                        isValidToConfirm={isValid}
                        {...popUpProps}
                        {...props}
                    />
                );
            }
            return (
                <Popconfirm title={title} onConfirm={onConfirm}>
                    <Button type="link" tooltip={label} {...props}>
                        {label}
                    </Button>
                </Popconfirm>
            );
        } else {
            return (
                <Button type="link" tooltip={label} onClick={onClick} {...props}>
                    {label}
                </Button>
            );
        }
    }
}

const style = {
    backTitleBar: {
        padding: '10px 20px',
        background: '#fff',
        boxShadow: '0 1px 9px #c8c5c5',
        zIndex: 99,
        lineHeight: 0
    },
    backTitleBarLeft: {
        boxSizing: 'border-box'
    },
    backTitleBarRight: {
        flex: 1
    }
};

function BackTitleBar({ onBack, children, actions = [] }) {
    const rightComps = [];
    for (const action of actions) {
        if (!action) {
            return;
        }
        if (rightComps.length !== 0) {
            rightComps.push(<Divider type="vertical" />);
        }
        rightComps.push(<ComplexButton button={action} />);
    }
    return (
        <Row type="flex" align="middle" style={style.backTitleBar}>
            <Row style={style.backTitleBarLeft}>
                <Button primary type="link" tooltip="返回" icon="cl:tuichu" onClick={onBack}></Button>
                <Divider type="vertical" />
            </Row>
            <Row type="flex" align="middle" justify="space-between" style={style.backTitleBarRight}>
                <div>{children}</div>
                <Row type="flex" align="middle">
                    {rightComps}
                </Row>
            </Row>
        </Row>
    );
}

function TitleBar({ onSaveDraft, onSavePass, onBack, loading }) {
    return (
        <BackTitleBar
            onBack={onBack}
            actions={[{
                label: '保存草稿',
                icon: 'save',
                disabled: loading === true,
                onClick: onSaveDraft,
            }, {
                label: '保存并审核',
                icon: 'save',
                disabled: loading === true,
                onClick: onSavePass,
            }]}
        >
            彩信编辑
        </BackTitleBar>
    );
}


const confirmationMessage = '您的编辑尚未保存，跳转页面将失去您的编辑结果，您确定要离开吗？';

class Editor extends Component {  // 根节点顶层组件

    static contextType = Context;

    componentWillMount() {
        this.state = {
            popup: '',
            approve: false,
            user: {},
            isSaving: false
        };
        this.dirty = true;
    }

    componentDidMount() {
        this.beforeunload = (e) => {
            if (this.dirty) {
                (e || window.event).returnValue = true;
                return confirmationMessage;
            }
        };
        window.addEventListener("beforeunload", this.beforeunload);
    }

    componentWillReceiveProps(nextProps, nextContext) {
        this.dirty = true;
    }

    componentWillUnmount() {
        window.removeEventListener("beforeunload", this.beforeunload);
    }

    onBack = () => {
        if (this.dirty) {
            Modal.confirm({
                title: "取消彩信编辑",
                content: confirmationMessage,
                onOk: () => this.goToParentUrl()
            });
        } else {
            this.goToParentUrl();
        }
    }

    goToParentUrl = () => {
        this.props.router.push('templates');
    }

    validate() {
        var data = this.context.state.data;
        if (!data.name) {
            message.warn("请填写名称");
            return true;
        }
        if (!data.subject) {
            message.warn("请填写主题");
            return true;
        }
        // if (!data.signature && this.props.channel.type == "share") {
        //     message.warn("请填写签名");
        //     return true;
        // }
        if (!data.signature) {
            message.warn("请填写签名");
            return true;
        }
        if (!data.type) {
            message.warn("请选择类型");
            return true;
        }
        if (this.context.getSize() > 81920) {
            message.warn("彩信大小不能超过80K");
            return true;
        }
        let content = data.content;
        let size = 0;
        content.map(item => {
            let list = item.value.match(/\$\{([^\}]*)\}/g)
            if (list) {
                let number = list.length;
                size = size + number;
            }
        })
        if (size > 8) {
            message.error("彩信变量个数不能超过8个");
            return true;
        }
        this.setState({ isSaving: true })
    }

    async onSave(status) {
        const { isSaving } = this.state;
        if (isSaving) {
            message.warn("正在保存中,请勿重复操作！")
            return
        }
        if (this.validate()) return;
        this.context.state.data.status = status;
        this.context.state.data.meta = { ...this.context.state.data.meta || {}, size: this.context.getSize() };
        message.loading("正在保存...");
        try {
            let channelType = this.props.channel.type
            var template = await TemplateService.save(this.context.state.data, channelType);
            this.setState({ isSaving: false })
            message.destroy();
            message.success("保存成功");
            if (status == 'pass')
                history.back();
        } catch (e) {
            message.destroy();
            message.error("保存失败");
        }
    }

    render() {
        return (
            <Layout>
                <Layout.Header style={{ zIndex: 1 }}>
                    <TitleBar
                        loading={this.state.isSaving}
                        onSaveDraft={this.onSave.bind(this, 'draft')}
                        onSavePass={this.onSave.bind(this, 'pass')}
                        onBack={this.onBack}
                    />
                </Layout.Header>
                <Layout>
                    <Layout.Sider width={350} slideable={false} collapsible={false}>
                        <SideBar
                            channel={this.props.channel}
                        />
                    </Layout.Sider>
                    <Layout.Content>
                        <Canvas
                            channel={this.props.channel}
                            isMember={this.props.isMember}
                        />
                    </Layout.Content>
                </Layout>
            </Layout>
        );
    }
}

export default Editor;
