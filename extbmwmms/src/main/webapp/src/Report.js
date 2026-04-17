import React from "react";
import { Layout, Tabs } from "@convertlab/c-design";
import MassSendList from './MassSendList'
import UploadList from './UploadList'

export default class Report extends React.Component {

    componentWillMount() {
        this.state = {
            menuKey: "massRecord"
        };
    }

    render() {
        return (
            <Layout>
                <Layout.Content>
                    <Tabs className="cl-tabs-page-level" type="card" defaultActiveKey="massRecord">
                        <Tabs.TabPane tab="群发记录" key="massRecord">
                            <MassSendList/>
                        </Tabs.TabPane>
                        <Tabs.TabPane tab="下载发送明细" key="upload">
                            <UploadList/>
                        </Tabs.TabPane>
                    </Tabs>
                </Layout.Content>
            </Layout>
        );
    }

}
