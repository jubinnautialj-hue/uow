import { fetch_tags } from './reducers/actions';
import * as React from 'react';
import { Select } from 'antd';
const Option = Select.Option;

export default class TagList extends React.Component {
  constructor(props) {
    super(props);
    this.state = {
      tags: props.inputValue
        ? props.inputValue.split(',').map(function (tag) {
            return { label: tag, value: tag, type: 'c' };
          })
        : [],
      inputValue: props.inputValue || '',
    };
    this.onChange = this.onChange.bind(this);
  }

  componentWillReceiveProps(nextProps) {
    var tagData = nextProps.tagData,
      tags;
    if (tagData && tagData.length) {
      tags = tagData.split(',');
      if (tags.length) {
        tags.pop();
      }
      tags = tags.map(function (tag) {
        var arr = tag.split(':');
        return { label: arr[0], value: arr[0], type: arr[1] };
      });
      this.setState({ tags: tags });
    }
    var inputValue = nextProps.inputValue;
    if (inputValue) {
      this.setState({
        inputValue: inputValue,
        tags: inputValue.split(',').map(function (tag) {
          return { label: tag, value: tag, type: 'c' };
        }),
      });
    }
  }

  componentDidMount() {
    const { dispatch } = this.props;
    dispatch(fetch_tags());
  }

  componentDidUpdate() {}

  deleteTag() {
    console.log('deleteTag');
  }

  onChange(tags) {
    if (tags instanceof Array) {
      tags = tags.map((tag) => {
        var tag_objs = this.props.all_tags.find((t) => t.value === tag);
        return tag_objs;
      });
    } else {
      tags = this.props.all_tags.find((t) => t.value === tags);
    }

    this.setState({ tags: tags });
    if (this.props.onChange) {
      this.props.onChange(tags);
    }
  }

  renderValue(option) {
    if (option.type === 'x') {
      return (
        <strong className="sys-label" style={{ color: 'orange' }}>
          {option.label}
        </strong>
      );
    }
    return <strong>{option.label}</strong>;
  }

  render() {
    var options = {
      value: this.state.tags,
      valueKey: 'value',
      addLabelText: '添加为新标签',
      multi: !this.props.single,
      allowCreate: true,
      placeholder: '标签',
      noResultsText: '无匹配标签',
      searchPromptText: '搜索',
      clearable: false,
      onChange: this.onChange.bind(this),
      options: this.props.all_tags,
      valueRenderer: this.renderValue,
      className: 'taglist',
    };
    return (
      <div className="tag-group">
        <Select
          showSearch
          mode={!this.props.single ? 'multiple' : undefined}
          optionFilterProp="children"
          notFoundContent="没有找到"
          defaultValue={this.state.inputValue ? this.state.inputValue.split(',') : []}
          onChange={this.onChange}
          style={{ minWidth: 200 }}
        >
          {this.props.all_tags.map((tag) => {
            return (
              <Option key={tag.value} value={tag.value}>
                {tag.label}
              </Option>
            );
          })}
        </Select>
      </div>
    );
  }
}

export { TagList };
