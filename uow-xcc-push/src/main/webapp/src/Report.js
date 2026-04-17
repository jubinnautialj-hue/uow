import React from "react";
import { Layout } from "@convertlab/c-design";
import MassSendList from './MassSendList';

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
                    <MassSendList/> 
                </Layout.Content>
            </Layout>
        );
    }

}
