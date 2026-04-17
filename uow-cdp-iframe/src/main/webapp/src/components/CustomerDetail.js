/**
 * @author yue on 16/12/22.
 * @fileOverview 群组详情页面。
 */
import React, { Component } from 'react';
import { PAGE } from '../constants/index';
// import Detail from '../../customer/components/detail/index';

export default class CustomerDetail extends Component {
  componentWillMount() {
    this.state = {};
  }

  onBackFromDetail = () => {
    const {
      router,
      routeParams: { id },
    } = this.props;
    router.push(`${PAGE.VIEW}/${id}`);
  };

  render() {
    const {
      params: { id },
      groupName,
      rights,
    } = this.props;
    // return (
    //   <Detail
    //     parentTitle={{ txt: groupName, onClick: this.onBackFromDetail }}
    //     rights={rights}
    //     id={id}
    //     onBack={this.onBackFromDetail}
    //   />
    // );
    return <div></div>;
  }
}
