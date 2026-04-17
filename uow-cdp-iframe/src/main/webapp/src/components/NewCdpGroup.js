
import { Layout } from '@convertlab/c-design';
import React, { Component } from 'react';
import { getTargetOrigin } from '../utils';
export default class NewCdpGroup extends Component {
  constructor(props) {
    super(props);
  }

  componentDidMount() {
  }

  render() {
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
        url = `${urlPrefix}/?segmentId=${segmentId}&type=${type}&&accessId=${accessId}&userId=${userId}&time=${time}&sign=${sign}`;
      } else {
        url =  `${urlPrefix}/?segmentId=${segmentId}&accessId=${accessId}&userId=${userId}&time=${time}&sign=${sign}`;
      }
    } else {
      url = `${urlPrefix}/?accessId=${accessId}&userId=${userId}&time=${time}&sign=${sign}`;
    }
    return (
      <Layout style={{ height: '100%' }}>
        <iframe style={style} src={url} sandbox="allow-scripts allow-forms allow-same-origin"></iframe>
      </Layout>
    );
  }
}
