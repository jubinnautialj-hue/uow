import React, { Component } from 'react';
import PropTypes from 'prop-types';
import { Select, Button } from '@convertlab/c-design';
import _ from 'lodash';

class SelectWithCreate extends Component {
  componentWillMount() {
    this.state = {
      inputValue: '', //输入框的值
    };
  }

  onChangeInput = (value) => {
    const { onSearch } = this.props;

    this.setState({
      inputValue: value,
    });
    onSearch && onSearch(value);
  };

  addNew = () => {
    const { inputValue } = this.state;
    const { onCreate } = this.props;

    onCreate && onCreate(inputValue);
  };

  render() {
    const { inputValue } = this.state;
    const {
      loading = false,
      placeholder = '',
      optionLabelKey = 'label',
      createText = '创建',
      options = [],
      value,
      onChange,
    } = this.props;

    const isNew = !options.find((item) => item[optionLabelKey] === inputValue);

    return (
      <Select
        value={value}
        onChange={onChange}
        placeholder={placeholder}
        loading={loading}
        onSearch={this.onChangeInput}
        style={{ width: '100%', marginLeft: 0 }}
        dropdownRender={(menu) => (
          <div className="ant-select-extend">
            {menu}
            {isNew && inputValue && (
              <div
                onMouseDown={(e) => e.preventDefault()}
                style={{ backgroundColor: '#fff', borderTop: '1px solid #92a6ac' }}
              >
                <Button type="link" icon="plus-circle" onClick={this.addNew}>
                  {`${createText} ${inputValue}`}
                </Button>
              </div>
            )}
          </div>
        )}
        showSearch
        filterOption={(input, option) =>
          option.props.children
            ? option.props.children.toLowerCase().indexOf(input.toLowerCase()) >= 0
            : false
        }
      >
        {options.map((item) => {
          return (
            <Select.Option key={item.id} value={item.id}>
              {item[optionLabelKey]}
            </Select.Option>
          );
        })}
      </Select>
    );
  }
}

SelectWithCreate.propTypes = {
  loading: PropTypes.bol, //loading
  value: PropTypes.string, //组件值
  placeholder: PropTypes.string, //placeholder
  optionLabelKey: PropTypes.string, //placeholder
  options: PropTypes.array, //选项
  onChange: PropTypes.func, //选值
  onCreate: PropTypes.func, //创建新的一项
  onSearch: PropTypes.func, //搜索
  createText: PropTypes.string, //创建按钮文字
};

export default SelectWithCreate;
