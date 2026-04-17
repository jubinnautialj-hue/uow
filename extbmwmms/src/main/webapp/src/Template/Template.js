import React from 'react';
import Editor from './Editor';
import './Template.less';
import Context from './Context';
import TemplateService from './TemplateService';
import { message } from '@convertlab/c-design';

class Template extends React.Component {
    constructor(props) {
        super(props);
        var data = {
            name: "",
            subject: "",
            campaignUuid: undefined,
            signature: "",
            type: 'marketing', // 默认营销类消息
            content: []
        };
        if (this.props.router.location.state) {
            var state = this.props.router.location.state;
            state = { ...state, content: JSON.parse(state.content) };
            data = TemplateService.convert.in(state);
            data.name = `复制_${data.name}`;
            delete data.id;
        }
        if (this.props.router.params.id) {
            message.loading("正在加载...");
            TemplateService.get(this.props.router.params.id)
                .finally(() => {
                    message.destroy();
                })
                .then(data => {
                    this.setState({ data: data });
                })
                .catch(e => {
                    message.error("加载失败");
                });
        }
        this.state = {
            data: data
        };
    }

    render() {
        return (
            <Context.Provider value={this}>
                <Editor
                    channel={this.props.channel}
                    isMember={this.props.isMember}
                    router={this.props.router}
                />
            </Context.Provider>
        );
    }

    getSize() {
        return this.state.data.content
            .map(content => content.type == 'text' ? (content.value.length - content.value.indexOf(',') - 1) / 4 * 3 : new Blob([content.value]).size)
            .reduce((a, b) => a + b, 0);
    }
}

export default Template;
