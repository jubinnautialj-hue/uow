import React, { Component } from 'react';
import { MainMenu, TitleBar, urls } from '@convertlab/ui-common';
import { message, Row, Col, Icon, Modal, Layout } from '@convertlab/c-design';
import LeftMenu from './components/LeftMenu';
import TagTable from './components/TagTable';
import {
  fetch_tags,
  fetch_all_dimensions,
  tag_merge,
  create_group,
  delete_group,
} from './reducers/actions';
import { connect } from 'react-redux';
import MergeTags from './components/MergeTags';

var TagService = require('@convertlab/ui-common').service.user.tag;

class App extends Component {
  constructor(props) {
    super(props);
    this.state = {
      dimension_edit_visible: false,
      showDialog: false,
      rules: [],
    };
  }

  componentDidMount() {
    const { fetch_all_dimensions, fetch_tags } = this.props;
    fetch_all_dimensions();
    fetch_tags();
    this.getModelRules();
    if (location.hash == '#create-static-tag')
      this.child.showCreateTags('staticTags');
    else if (location.hash == '#create-smart-tag')
      this.child.showCreateTags('ruleTags');
  }

  getModelRules = () => {
    TagService.getModelRules().then((res) => {
      if (!res.error) {
        this.setState({ rules: res });
      }
    });
  };

  fetch_tags = (dimension) => {
    const { fetch_tags } = this.props;
    fetch_tags(dimension);
  };

  merge_tag = (fromTag, toTage) => {
    const { tag_merge } = this.props;
    tag_merge(fromTag, toTage);
  };

  open_remark = () => {
    window.location.href = `${urls.help}?helpPath=/hc/kb/article/1020608`;
  };

  renderDialog = () => {
    return (
      <MergeTags
        onClose={() => this.setState({ showDialog: false })}
        all_tags={this.props.tags}
        tag_merge={this.merge_tag}
      />
    );
  };

  onRef = (ref) => {
    this.child = ref;
  };

  buildNewTags = (tag) => {
    const { key, url } = tag;
    if (url) {
      window.location.pathname = url;
    } else {
      this.child.showCreateTags(key);
    }
  };

  onDelete = (rule) => {
    const { dimensions, group_delete } = this.props;
    const { modelType, group_id, dimension } = rule;
    const contentRules = this.state.rules.find((item) => item.modelType === 'model_content_tag');
    const deleteId = dimensions.find((d) => d.dimensionKey === dimension).id;
    Modal.confirm({
      title: '确定删除?',
      content: '规则删除后，将删除该标签分组及包含的所有模型标签',
      onOk: () => {
        if (modelType) {
          TagService.deleteModelRule({ modelType })
            .then(() => {
              group_delete(deleteId);
            })
            .fail((err) => {
              message.error('删除失败');
            });
        } else {
          const { definition } = contentRules;
          delete definition[`model_content_tag${group_id.toString().split(',')[0]}`];
          const query = {
            definition: {
              ...definition,
              category: 'model_content_tag',
            },
            version: 1,
            category: 'model_tag',
          };
          TagService.addModelRule(query)
            .then((res) => {
              group_delete(deleteId);
            })
            .fail((err) => {
              message.error('删除失败');
            });
        }
      },
    });
  };

  render() {
    const { dimensions, editable, rights } = this.props;
    const { showDialog, rules } = this.state;
    const allTags = [
      {
        key: 'staticTags',
        label: '静态标签',
        description: "手动创建或文件上传",
        icon: 'cl:biaoqian',
      },
      {
        key: 'ruleTags',
        label: '智能标签',
        description: "规则创建，可固定周期计算",
        icon: 'cl:guize',
      },
      {
        key: 'extTags',
        label: '外部标签',
        description: "外部系统生成，文件导入系统",
        url: urls.ext_tag,
        icon: 'cl:waibubiaoqian',
      }
    ];
    if (rights('feature.modeltag')) {
      allTags.splice(2, 0, {
        key: 'modalTags',
        label: '模型标签',
        description: "模型创建，可固定周期计算",
        url: urls.model_tag,
        icon: 'cl:moxing',
      })
    }
    const right_buttons = [
      {
        text: "如何设置",
        icon: 'question-circle',
        onClick: this.open_remark,
      },
    ];
    if (editable) {
      right_buttons.push({
        text: '新建标签',
        icon: 'plus-circle',
        popover: {
          className: "clas",
          placement: "bottom",
          content: (
            <div className='create-menu shadow-story ant-btn-link-blur'>
              {allTags.map((tag) => {
                const { key, icon, label, description } = tag;
                return (
                  <section name='medium'>
                    <Row
                      className='tagBlock shadow-block'
                      align='middle'
                      onClick={() => this.buildNewTags(tag)}
                    >
                      <Col span={4} className={`tagBlock-icon ${key}`} >
                        <Icon type={icon} />
                      </Col>
                      <Col span={18}>
                        <div className='tagType'>{label}</div>
                        <div className='tagDesc'>{description}</div>
                      </Col>
                    </Row>
                  </section>
                )
              })}
            </div>
          )
        },
      });
    }

    return (
      <Layout >
        <Layout.Header >
          <MainMenu />
          {/* <TitleBar title={{ txt: '客户标签' }} /> */}
        </Layout.Header>

        <Layout>
          <Layout.Sider>
            <LeftMenu dimensions={dimensions} fetch_tags={this.fetch_tags} />
          </Layout.Sider>
          <Layout.Content>
            <TagTable
              rules={rules}
              editable={editable}
              dimensions={dimensions}
              onRef={this.onRef}
              rights={rights}
              right_buttons={right_buttons}
            />
          </Layout.Content>
        </Layout>
        {showDialog && this.renderDialog()}
      </Layout>
    );
  }
}

function mapStateToProps(state) {
  const { dimensions, selected_dimension, tags } = state;

  return {
    dimensions,
    selected_dimension,
    tags,
  };
}

const mapDispatchToProps = (dispatch, ownProps) => {
  return {
    create_group: (name, parentKey) => dispatch(create_group(name, parentKey)),
    fetch_tags: (dimension) => dispatch(fetch_tags(dimension)),
    fetch_all_dimensions: () => dispatch(fetch_all_dimensions()),
    tag_merge: (fromTag, toTage) => dispatch(tag_merge(fromTag, toTage)),
    group_delete: (id) => dispatch(delete_group(id)),
  };
};

export default connect(mapStateToProps, mapDispatchToProps)(App);
