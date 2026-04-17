import React from 'react';
import ReactDOM from 'react-dom';
import Header from './Header';
import Model from './Model';
import Channel from './Channel';
import CustomerProperty from './CustomProperty';
import { LocaleProvider } from 'antd';
import enUS from 'antd/es/locale-provider/en_US';
import zhCN from 'antd/es/locale-provider/zh_CN';
import BannerService from './services/banner';
import ModalAction from './ModalAction';
import './index.less';

import { Router, hashHistory, Route } from 'react-router';

class Index extends React.Component {
    render() {
        var { props } = this;
        if (props.location.pathname.includes('modalAction')) {
            return <>{props.children}</>
        }
        console.log(props, 'props');
        return <Header title="资源位列表" {...props}>
            {props.children}
        </Header>;
    }
}

ReactDOM.render((
    <LocaleProvider locale={localStorage.locale ? enUS : zhCN}>
        <Router history={hashHistory}>
            <Route path="/" component={props => <Index {...props} />}>
                <Route path="/channel/:id" component={props => <Channel {...props} />}
                    onEnter={async (nextState, replace, callback) => {
                        if (window.temporaryModelId)
                            await BannerService.deleteModel(window.temporaryModelId);
                        delete window.temporaryModelId;
                        callback();
                    }}
                />
                <Route path="/channel/:id/model/(:model)" component={(props) => <Model {...props} />} />
                <Route path="/channel/:id/custom-property" component={(props) => <CustomerProperty {...props} />} />
                <Route path="/modalAction" component={(props) => <ModalAction {...props} />} />
            </Route>
        </Router>
    </LocaleProvider>
), document.getElementById('content'));

