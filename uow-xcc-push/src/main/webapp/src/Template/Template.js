import React from 'react';
import Editor from './Editor';
import './Template.less';
import Context from './Context';
import TemplateService from './TemplateService';
import { message } from '@convertlab/c-design';
import MmsService from "../services/mms";

// mock
// import data from '../mock/getTemplate.json';

class Template extends React.Component {
    constructor(props) {
        super(props);
        var data = {
            creator: "",
            callValue: "",
            campaignMeta: "",
            creatorId: null,
            dateCreated: "",
            id: null,
            groupId: null,
            imgMeta: null,
            imgUrl: "",
            isCall: true,
            shortText: "",
            status: "",
            lastUpdated: "",
            tenantId: null,
            text: "",
            title: "",
            type: "service",
            uuid: "",
            name: "",
            vinsListName: "",
            visibleFrom: "",
            visibleTo: ""
        };
        // if (this.props.router.location.state) {
        //     var state = this.props.router.location.state;
        //     state = { ...state };
        //     data = TemplateService.convert.in(state);
        //     data.internalTitle = `复制_${data.internalTitle}`;
        //     delete data.id;
        // }
        if (this.props.router.params.id) {
            message.loading("正在加载...");
            TemplateService.get(this.props.router.params.id)
                .then(data => {
                    // const data = require('../mock/getTemplate.json');
                    this.setState({ data: data });
                })
                .catch(e => {
                    message.error("加载失败");
                })
                .finally(() => {
                    message.destroy();
                });
        }
        this.state = {
            data: data
        };
    }

    componentDidMount() {
        // if (!this.props.router.params.id) {
        //     MmsService.getChannels().then(
        //         channels => {
        //             const channelId = channels[0].id;
        //             if (channelId) {
        //                 const data = this.state.data;
        //                 data.channelId = channelId;
        //                 this.setState({ data });
        //             }
        //         },
        //         (err) => {
        //             console.log(err);
        //         }
        //     );
        // }
    }

    render() {
        return (
            <Context.Provider value={this}>
                <Editor
                    isMember={this.props.isMember}
                    router={this.props.router}
                />
            </Context.Provider>
        );
    }
}

export default Template;
