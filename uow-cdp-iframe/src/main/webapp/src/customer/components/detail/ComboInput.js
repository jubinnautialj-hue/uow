import { Tooltip } from '@convertlab/c-design';
import React, { Component } from 'react';
import './ComboInput.less';
export default class ComboInput extends Component {
  componentDidMount() {
    this.addListener();
  }

  componentWillUnmount() {
    this.removeListener();
  }

  removeListener = () => {
    if (this.clickEvent) {
      document.removeEventListener('click', this.clickEvent);
    }

    if (this.enterEvent) {
      document.removeEventListener('keydown', this.enterEvent);
    }
  };

  addListener = () => {
    this.clickEvent = (e) => {
      if (
        !$(e.target).parents('.combo-input')[0] &&
        !$(e.target).parents('.anticon-close-circle')[0] && // not clear button
        !$(e.target).parents('.ant-calendar-picker-container')[0] && // not in calender picker
        !$(e.target).parents('.ant-select-dropdown')[0] && // not in select picker
        !$(e.target).parents('.ant-cascader-menus')[0] && // not in cascader picker
        !e.target.classList.contains('ant-calendar-year-panel-year') && // not click cascader year
        !e.target.classList.contains('ant-calendar-month-panel-month') && // not click cascader year
        !e.target.classList.contains('ant-cascader-picker-clear') && // not click cascader cancel
        !e.target.classList.contains('ant-calendar-picker-clear') // not click cascader cancel
      ) {
        this.props.onCancel();
        this.removeListener();
      }
    };

    this.enterEvent = (e) => {
      if (e.keyCode == 13) {
        if (this.props.onOk() !== true) {
          this.removeListener();
        }
      }
    };

    document.addEventListener('click', this.clickEvent);
    document.addEventListener('keydown', this.enterEvent);
  };

  onOk = (e) => {
    e.stopPropagation();
    this.props.onOk();
  };

  render() {
    const { children, info } = this.props;

    const btn = <div className="btn" onClick={this.onOk} />;
    return (
      <div className="combo-input">
        {children}
        {info ? <Tooltip title={info}>{btn}</Tooltip> : btn}
      </div>
    );
  }
}
