import { Badge, Button, message, Row, Select, Tag } from '@convertlab/c-design';
import { service, urls } from '@convertlab/ui-common';
import React, { Component } from 'react';
import ItemListBlock from './ItemListBlock';
import './TagList.less';
const TagService = service.user.tag;

const COLOR_MAP = {
  STATIC: '#ef9e49',
  RULE: '#73cbe8',
  MODEL: '#9989fb',
};

export default class TagList extends Component {
  componentWillMount() {
    this.state = {
      selectedTags: [],
      allTags: [],
      model_rule_tag: [],
      contentTags: this.props.contentTags || [],
      loading: true,
    };
  }

  componentDidMount() {
    const queryData = {
      page: 1,
      rows: 100,
      category: 'static_tag',
      type: false,
    };
    TagService.query(queryData).then((data) => {
      //过滤固定标签
      const rows = data.rows.filter((x) => x.editable);
      // remove duplicate
      const tagMap = {};
      rows.map((item) => (tagMap[item.name] = item.name));
      this.setState({
        allTags: Object.keys(tagMap).map((name) => ({ label: name, id: name })),
        loading: false,
      });
    });

    this.getSelectedTags();
  }

  componentWillReceiveProps(nextProps) {
    if (nextProps.contentTags != this.props.contentTags) {
      this.setState({
        contentTags: nextProps.contentTags
          .filter((tag) => tag.tag && tag.tag != 'null')
          .sort((a, b) => b.totalRate - a.totalRate),
      });
    }
  }

  getSelectedTags = () => {
    TagService.getSingleCustomerTags(this.props.id).then((tags) => {
      const staticTags = tags.filter((v) => v.category === 'static_tag');
      const model_rule_tag = tags.filter(
        (v) => v.category === 'rule_tag' || v.category === 'model_tag'
      );
      this.setState({
        selectedTags: staticTags,
        model_rule_tag,
      });
    });
  };

  onSelect = (value) => {
    const id = this.props.id;
    const nameReg = /^[^!\@\$#%^&*+|\\{}\[\]:;?<>`\'\"\=,/]+$/;
    if (!nameReg.test(value)) {
      return message.warn('标签名称存在特殊符号');
    }
    TagService.createTag({ customerId: id, tags: [{ name: value }], category: 'static_tag' }).then(
      (res) => {
        if (res.error) {
          message.info(res.error.info);
        } else {
          this.setState({
            selectedTags: this.state.selectedTags.concat({
              tagName: value,
              category: 'static_tag',
            }),
          });
        }
      }
    );
  };

  onDeselect = (value) => {
    TagService.removeTag(this.props.id, [value]).then(() => {
      this.setState({
        selectedTags: this.state.selectedTags.filter((x) => x.tagName !== value),
      });
    });
  };

  onSearch = (value) => {
    if (this.timeout) {
      clearTimeout(this.timeout);
      this.timeout = null;
    }
    this.timeout = setTimeout(() => {
      this.setState({ loading: true });
      const queryData = {
        q: value,
        page: 1,
        rows: 200,
        category: 'static_tag',
        type: false,
      };
      TagService.query(queryData).then((data) => {
        const arr = data.rows.map((tag) => ({ id: tag.name, label: tag.name }));
        this.setState({
          allTags: arr,
          loading: false,
        });
      });
    }, 300);
  };

  render() {
    const { writePermission, id } = this.props;
    const { allTags, selectedTags, contentTags, model_rule_tag, loading } = this.state;
    const valueTags = [];
    model_rule_tag.map((tag) => {
      if (tag.valueAble) {
        tag.values.map((val) => {
          valueTags.push({
            category: tag.category,
            tagValue: `${tag.tagName}：${val}`,
          });
        });
      } else {
        valueTags.push({
          category: tag.category,
          tagValue: tag.tagName,
        });
      }
    });
    const tags = selectedTags.map((x) => x.tagName);
    return (
      <>
        <ItemListBlock
          title="客户标签"
          extra={
            <Button
              target="_blank"
              href={`${urls.customer_ext_tag}?${id}`}
              type="link"
              icon="cl:chaxun"
            >
              查看外部标签
            </Button>
          }
          editable
          className="cl-block-static"
        >
          <Select
            loading={loading}
            mode="tags"
            disabled={!writePermission}
            searchPlaceholder="搜索"
            placeholder="输入静态标签搜索"
            value={tags}
            onSearch={this.onSearch}
            onDeselect={this.onDeselect}
            onSelect={this.onSelect}
          >
            {allTags.map(({ id, label }) => {
              return (
                <Select.Option value={id} title={label}>
                  {label}
                </Select.Option>
              );
            })}
          </Select>
          <div style={{ padding: 20 }}>
            {valueTags.map(({ category, tagValue }) => (
              <Tag
                className={`cl-tag ${category === 'rule_tag' ? 'cl-tag-smart' : 'cl-tag-model'}`}
              >
                {tagValue}
              </Tag>
            ))}
          </div>
        </ItemListBlock>

        <Row type="flex" justify="space-around" style={{ marginBottom: 20 }}>
          <Badge color={COLOR_MAP.STATIC} text="静态标签" />
          <Badge color={COLOR_MAP.RULE} text="智能标签" />
          <Badge color={COLOR_MAP.MODEL} text="模型标签" />
        </Row>

        <ItemListBlock title="阅读过内容的标签">
          {contentTags.map(({ id, tag, totalRate }) => (
            <Tag key={id} className="cl-tag cl-tag-content">
              {`${tag} (${totalRate})`}
            </Tag>
          ))}
        </ItemListBlock>
      </>
    );
  }
}
