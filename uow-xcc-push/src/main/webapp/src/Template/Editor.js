import React, { Component } from 'react';
import { Layout, Modal, Row, Popconfirm, Button, Divider, message, Col, Card, Icon } from '@convertlab/c-design';
import MainContent from './MainContent';
import Canvas from './Canvas';
import Context from "./Context";
import './Editor.less';
import TemplateService from "./TemplateService";
import MmsService from "../services/mms";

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
                <Button primary type="link" tooltip="Back" icon="cl:tuichu" onClick={onBack}></Button>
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
            actions={[
                // {
                //     label: '保存草稿',
                //     icon: 'save',
                //     disabled: loading === true,
                //     onClick: onSaveDraft,
                // }, 
                {
                    label: 'Save',
                    icon: 'save',
                    disabled: loading === true,
                    onClick: onSavePass,
                }]}
        >
            Message Edit
        </BackTitleBar>
    );
}


const confirmationMessage = 'Your edits have not been saved, jump page will lose your edits, are you sure you want to leave?';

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
                title: "Cancel Edit",
                content: confirmationMessage,
                onOk: () => this.goToParentUrl(),
                okText: 'Ok',
                cancelText: 'Cancel'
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
            message.warn("Message name cannot be empty");
            return true;
        }
        if (!data.uuid) {
            message.warn("Please Select Associated marketing campaign");
            return true;
        }
        if (!data.type) {
            message.warn("Please input Type");
            return true;
        }
        if (!data.title) {
            message.warn("Please input Title");
            return true;
        }
        if (!data.text) {
            message.warn("Please input Text");
            return true;
        }
        if (data.isCall && !data.callValue) {
            message.warn("Please input Call Button Phone Number");
            return true;
        }
        if (data.isCall && !data.callValue.match(/^(\+){0,1}[\d]{6,50}$/)) {
            message.warn("Non-compliant phone number");
            return true;
        }
        if (!data.shortText) {
            message.warn("Please input Short Text");
            return true;
        }
        if (!data.visibleFrom || !data.visibleTo) {
            message.warn("Please Select Visible From - Visible To");
            return true;
        }
        // if (!data.imgUrl) {
        //     message.warn("Please upload image");
        //     return true;
        // }
        this.setState({ isSaving: true })
    }

    addToFolder = (folderId, contentIds, type) => {
        return $.ajax({
          url: `/folder/addToFolder`,
          type: 'POST',
          data: JSON.stringify({
            folderId: parseInt(folderId) || 0,
            contents: contentIds,
            type: type,
          }),
          headers: {
            Accept: 'application/json',
            'Content-Type': 'application/json;charset=UTF-8',
          },
        });
    };
    changeGroup = (templateId, folderId) => {
        let body = {
            templateIds: templateId ? [templateId] : [],
            groupId: folderId == "NONE" ? 0 : folderId
        };
        MmsService.changeGroup(body).then(res => {
            if (res.errcode === 0) {
                // const selectedFolder = data.items.find(item => item.id == data.folderId) || this.state.selectedFolder;
                // this.setState({
                //     selectedFolder,
                //     selectedRowKeys: [],
                //     folders: data.items,
                //     page: 1
                // }, this.loadTemplates);
            }
        });
    }
    async onSave(status) {
        const { isSaving } = this.state;
        const { router } = this.props;
        if (isSaving) {
            message.warn("正在保存中,请勿重复操作！")
            return
        }
        if (this.validate()) return;
        const data = this.context.state.data;
        const { id, groupId, type, title, vinsListName, imgUrl,
            visibleFrom, visibleTo, text, shortText, uuid, callValue, name, isCall } = data;
            let tempGroupId;
            if ((groupId || router.location.query.groupId) == -1) {
                tempGroupId = 0;
            } else {
                tempGroupId = groupId || router.location.query.groupId;
            }
        // this.context.state.data.meta = { ...this.context.state.data.meta || {}, size: this.context.getSize() };
        message.loading("正在保存...");
        const parameters = {
            uuid: uuid,
            groupId: tempGroupId,
            name: name,
            vinsListName: vinsListName,
            imgUrl: imgUrl,
            type: type, //'service', 'contract', 'product'
            title: title,//标题
            text: text,//内容
            isCall: isCall,//开关
            callValue: callValue,//电话
            shortText: shortText,//内容
            visibleFrom: visibleFrom,//开始时间
            visibleTo: visibleTo,//结束时间
        };
        try {
            let response = await TemplateService.save(parameters, id);
            if (response.errcode === 0) {
                // this.addToFolder(groupId || router.location.query.groupId, [response.id], 'xcc');
                // this.changeGroup(response.id, groupId || router.location.query.groupId);
                this.setState({ isSaving: false });
                message.destroy();
                message.success("保存成功");
                // if (status == 'pass') {
                history.back();
                // }
            } else {
                this.setState({ isSaving: false });
                message.destroy();
                message.error(response.errmsg);
            }
        } catch (e) {
            this.setState({ isSaving: false });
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
                        // onSaveDraft={this.onSave.bind(this, 'draft')}
                        onSavePass={this.onSave.bind(this)}
                        onBack={this.onBack}
                    />
                </Layout.Header>
                <Layout.Content>
                    {/* <Layout.Sider width={350} slideable={false} collapsible={false}>
                        <Canvas
                            channel={this.props.channel}
                            isMember={this.props.isMember}
                        />
                    </Layout.Sider>
                    <Layout.Content>
                        <MainContent
                            channel={this.props.channel}
                        />
                    </Layout.Content> */}
                    <Row type="flex" gutter={[20,20]}>
                        <Col span={8} style={{ position: 'relative', padding: '10px 0 0' }}>
                            <Card
                                // style={{ position: 'fixed' }}
                                className="uow-push-editor-preview"
                                title={
                                    <>
                                        {' '}
                                        <Icon type="eye" /> Message preview{' '}
                                    </>
                                }
                            >
                                <Canvas
                                    isMember={this.props.isMember}
                                />
                            </Card>
                        </Col>
                        <Col span={15} offset={1}>
                            <Card
                                className="uow-push-editor-settings"
                                title={
                                    <>
                                        <Icon type="file-text" /> Message settings
                                    </>
                                }
                            >
                                <MainContent />
                            </Card>
                        </Col>
                    </Row>
                </Layout.Content>
            </Layout>
        );
    }
}

export default Editor;
