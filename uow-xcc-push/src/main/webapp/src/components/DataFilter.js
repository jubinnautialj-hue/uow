/**
 * Created by huangling on 27/10/2017.
 */

import { filter } from '@convertlab/ui-common';
import { Spin } from 'antd';
import React, { Component } from 'react';
import './DataFilter.less';
const Filter = filter.Filter;
const Util = filter.Util;
var { getFilterCategoryData } = require('@convertlab/ui-common').filter.Util;

const AnyOption = { label: '--不限--', value: 'any' };
const INIT_DATA = {
  exp: 5,
  daily: 1,
  month: 1,
  total: 1,
  filter: {
    category: "event.c_events",
    cdpColumn: undefined,
    constraint: {},
    parameter: {},
    property: "c_subscription_cancelled",
    property_type: undefined,
    udo: undefined
  },
  isNew: true,
  condition: {},
};
export default class DataFilter extends Component {
  componentWillMount() {
    const { isUdoData = false, filter } = this.props;
    this.state = {
      categories: [],
      loading: true,
      // filter: {
      //   category: `${isUdoData ? 'udo.event' : 'customer.event'}`,
      //   constraint: {},
      //   parameter: {},
      //   property: `${isUdoData ? 'any' : ''}`,
      // },
      filter: filter || {
        category: `${isUdoData ? 'udo.event' : 'customer.event'}`,
        constraint: {},
        parameter: {},
        property: `${isUdoData ? 'any' : ''}`,
      }
    };
  }

  componentDidMount() {
    this.getCategories();
  }

  getCategories = () => {
    const { metas, isUdoData } = this.props;
    // in case of category changed
    const groupCategory = Util.getFilterCategoryData({
      categoryKeys: isUdoData ? 'udo.event' : 'customer.events',
      metas: { ...metas },
      excludeMap: {
        submit_form_data: true,
        'event.campaign': true,
      },
      filterKey: 'showInTimeline',
    });

    groupCategory.map((category) => {
      if (category.children && category.children.length > 0) {
        category.children.unshift(AnyOption);
      }
    });

    this.setState({
      categories: groupCategory,
      loading: false,
    });
  };

  onConfirm = () => {
    const filter = this.filter.onConfirm(true, true);
    const { category, property } = filter;
    const { categories } = this.state;
    let events = '';
    if (category !== 'customer.event') {
      if (property === AnyOption.value) {
        let children = [];
        if (category === 'event.cp_events') {
          children = categories
            .find((c) => c.value === category)
            .children.reduce((pre, curr) => (curr.children ? pre.concat(curr.children) : pre), []);
        } else {
          children = categories.find((c) => c.value === category).children;
        }

        events = children
          .filter((item) => item.value !== AnyOption.value)
          .map((item) => item.value)
          .join(',');
      } else {
        events = property;
      }
    }

    this.setState({ filter });
    this.props.onChange(events, filter);
  };

  render() {
    const { filter, categories, loading } = this.state;
    const { metas } = this.props;
    if (loading) {
      return <Spin />;
    }

    return (
      <Filter
        className="customer-events-data-filter"
        ref={(node) => (this.filter = node)}
        filter={filter}
        metas={metas}
        categories={categories}
        divider="/"
        handlerMap={{}}
        onChange={this.onConfirm}
      />
    );
  }
}
