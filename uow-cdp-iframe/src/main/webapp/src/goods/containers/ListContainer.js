import React, { Component } from 'react';
import { connectComponent } from '../store/reduxUtility';
import List from './List';
import Details from './Details';

var { GOODS_DISPLAY } = require('@convertlab/ui-common').util;

class ListContainer extends Component {
  render() {
    const {
      location: {
        pathname,
        query: { refresh },
      },
    } = this.props;
    const isList = pathname === '/list';

    this.props.setMainMenu({
      title: isList ? `${GOODS_DISPLAY.name}列表` : `${GOODS_DISPLAY.name}详情`,
    });

    return (
      <>
        <List className={isList ? '' : 'hide'} refresh={refresh} />
        {!isList && <Details rights={this.props.rights} />}
      </>
    );
  }
}

export default connectComponent({
  component: ListContainer,
  stateProps: [],
  actionProps: ['setMainMenu'],
});
