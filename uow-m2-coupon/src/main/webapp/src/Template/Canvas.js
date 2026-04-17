import { Icon, Tabs, message } from 'antd';
import React, { Component } from 'react';
const TabPane = Tabs.TabPane;
import Context from './Context';
import Preview from './Preview';
import './Canvas.less';
import TemplateService from './TemplateService';

class Canvas extends Component {
    static contextType = Context;

    componentWillMount() {
        this.state = {
            popup: '',
            approve: false,
            user: {},
            isSaving:false
        };

        this.dirty = true;
    }

    componentDidMount() {
        this.beforeunload = (e) => {
            if (this.dirty) {
                const confirmationMessage = '您的编辑尚未保存，跳转页面将失去您的编辑结果，您确定要离开吗？';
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

    async save(status) {
        const { isSaving } = this.state
        if(isSaving){
            message.warn("正在保存中,请勿重复操作！")
            return
        }
        if (this.validate()) return;
        this.context.state.data.status = status;
        this.context.state.data.meta = { ...this.context.state.data.meta||{},size: this.context.getSize() };
        message.loading("正在保存...");
        try {
            let channelType = this.props.channel.type
            console.log(this.context.state.data)
            var template = await TemplateService.save(this.context.state.data,channelType);
            console.log(template)
            if (template.id) {
                this.setState({ isSaving:false })
                message.destroy();
                message.success("保存成功");
            if (status == 'pass')
                history.back();
            } else {
                this.setState({ isSaving:false })
                message.destroy();
                message.error(template.error.message);
            }
            
        } catch (e) {
            message.destroy();
            message.error("保存失败");
        }
    }

    validate() {
        var data = this.context.state.data;
        console.log(this.props)
        if (!data.name) {
            message.error("请填写名称");
            return true;
        }
        // if (!data.subject) {
        //     message.error("请填写主题");
        //     return true;
        // }
        if (!data.signature && this.props.channel.type == "share") {
            message.error("请填写签名");
            return true;
        }
        if (!data.templateId) {
            message.error("请填写联通模板ID");
            return true;
        }
        if (!data.type) {
            message.error("请选择类型");
            return true;
        }
        if (this.context.getSize() > 81920) {
            message.error("彩信大小不能超过80K");
            return true;
        }
         this.setState({ isSaving:true })
    }

    render() {
        return (
            <div className="canvas">
                <div className="toolbar">
                    <div style={{ display: 'inline-block', maxWidth: 300, paddingLeft: 10 }}>
                        <Tabs onChange={(pageType) => setPageType(pageType)} style={{ marginTop: '16px' }} type="card"
                            activeKey=".">
                            <TabPane tab={<span><Icon type="file-text" />彩信编辑</span>} key="." />
                        </Tabs>
                    </div>
                    <div style={{ display: 'inline-block', float: 'right' }}>
                        <div className="sys_btn" onClick={this.save.bind(this, 'pass')}>
                            <Icon type=" fa fa-paper-plane-o" />
                            <span>保存</span>
                        </div>
                        <div className="sys_btn" onClick={this.save.bind(this, 'draft')}>
                            <Icon type="save" />
                            <span>保存草稿</span>
                        </div>
                        <div className="sys_btn" onClick={() => { history.back(); }}>
                            <Icon type="rollback" />
                            <span>返回</span>
                        </div>
                    </div>
                </div>
                <Preview channel={this.props.channel}/>
            </div>
        );
    }
}

export default Canvas;
