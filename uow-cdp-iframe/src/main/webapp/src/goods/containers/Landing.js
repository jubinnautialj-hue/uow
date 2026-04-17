import React, { Component } from 'react';
import { withRouter } from 'react-router';
import { Layout } from '@convertlab/c-design';
import { MainMenu } from '@convertlab/ui-common';
import { connectComponent } from '../store/reduxUtility';
import SideBar from '../components/SideBar';

class Landing extends Component {
  render() {
    const { children, location, mainMenu } = this.props;

    return (
      <Layout>
        <Layout.Header>
          <MainMenu title={mainMenu?.title} />
          {location.pathname.indexOf('list/id=') < 0 && <SideBar />}
        </Layout.Header>
        <Layout>{children}</Layout>
      </Layout>
    );
  }
}

export default connectComponent({
  component: withRouter(Landing),
  stateProps: ['mainMenu'],
  actionProps: [],
});
