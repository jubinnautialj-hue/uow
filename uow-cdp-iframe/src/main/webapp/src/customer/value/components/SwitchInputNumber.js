import React from 'react';
import { InputNumber, Switch } from '@convertlab/c-design';

export default class SwitchInputNumber extends React.Component {
  constructor(props) {
    const value = props.value || 0;

    super(props);
    this.state = {
      value,
    };
  }

  onChangeScoreType = (scoreType) => {
    let { value } = this.state;
    value = -1 * value;
    this.setState({ value });

    if (this.props.onChange) {
      this.props.onChange(value);
    }
  };

  onChangeScoreValue = (val) => {
    let { value } = this.state;
    value = (value >= 0 ? 1 : -1) * val;
    this.setState({ value });

    if (this.props.onChange) {
      this.props.onChange(value);
    }
  };

  render() {
    const {
      disabled = false,
      checkedChildren = '加',
      unCheckedChildren = '减',
      style = { width: '60px' },
      min = 0,
      max = 10000,
      step = 1,
    } = this.props;

    const { value = 0 } = this.state;

    return (
      <>
        <Switch
          checkedChildren={checkedChildren}
          unCheckedChildren={unCheckedChildren}
          checked={value >= 0}
          disabled={disabled}
          onChange={this.onChangeScoreType}
        />
        <InputNumber
          style={style}
          min={min}
          max={max}
          step={step}
          value={Math.abs(value)}
          disabled={disabled}
          onChange={this.onChangeScoreValue}
        />
      </>
    );
  }
}
