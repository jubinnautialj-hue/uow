
import { Layout } from '@convertlab/c-design';
import React, { Component } from 'react';
import { getTargetOrigin } from '../../utils';
export default class NewVehicleCdpGroup extends Component {
  constructor(props) {
    super(props);
  }

  componentDidMount() {
  }

  render() {
    // cd int环境对应uow stg
    let targetOrigin = getTargetOrigin();
    const urlPrefix = `${targetOrigin}/cdpUowIframeV2`;
    const style = {
      height: "100%",
      border: "none",
      backgroundColor: "#fff"
    };
    const { segmentId, type, signInfo: { accessId, userId, time, sign } } = this.props;
    let url;
    if (segmentId) {
      if (type === 'copy') {
        url = `${urlPrefix}/vehicle?segmentId=${segmentId}&type=${type}&accessId=${accessId}&userId=${userId}&time=${time}&sign=${sign}`;
      } else {
        url = `${urlPrefix}/vehicle?segmentId=${segmentId}&accessId=${accessId}&userId=${userId}&time=${time}&sign=${sign}`;
      }
    } else {
      url = `${urlPrefix}/vehicle?accessId=${accessId}&userId=${userId}&time=${time}&sign=${sign}`;
    }
    return (
      <Layout style={{ height: '100%' }}>
        <iframe style={style} src={url} sandbox="allow-scripts allow-forms allow-same-origin"></iframe>
      </Layout>
    );
  }
}
