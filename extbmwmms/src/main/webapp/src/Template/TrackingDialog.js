import React, { Component } from 'react';
import PropTypes from 'prop-types';
import { Modal, Select } from '@convertlab/uilib';
import { Radio, Row, Input, message, Checkbox, Button, Col, Spin } from '@convertlab/c-design';
var DesignerService = require('@convertlab/ui-common').service.content.designer;
var FileManagerService = require('@convertlab/ui-common').service.content.fileManager;
var TagService = require('@convertlab/ui-common').service.user.tag;
var SourceContentService = require('@convertlab/ui-common').service.user.sourceContent;
const MetaService = require('@convertlab/ui-common').service.meta.meta;
var UserService = require('@convertlab/ui-common').service.user.user;
import LinkVariableSetting, { getFullHref, splitUrlAndParams } from './LinkVariableSetting';

const RadioGroup = Radio.Group;
import './TrakingDialog.less';

const HERF_TYPE = {
  LINK: 'link',
  ANCHOR: 'anchor',
  TEL: 'tel',
  SMS: 'sms',
  DOCUMENT: 'document',
};

const HREF_TYPE_DESC = {
  [HERF_TYPE.LINK]: {
    inputHint: '输入任意链接或从下拉框选择微页面',
    inputLabel: '链接地址',
    label: '链接',
  },
  [HERF_TYPE.ANCHOR]: {
    inputHint: '选择一个模块',
    inputLabel: '模块:',
    label: '模块锚点',
  },
  [HERF_TYPE.TEL]: {
    inputHint: '输入电话号码',
    inputLabel: '电话号码',
    label: '拨打电话',
  },
  [HERF_TYPE.SMS]: {
    inputHint: '输入手机号码',
    inputLabel: '手机号码:',
    label: '发送短信',
  },
  [HERF_TYPE.DOCUMENT]: {
    inputHint: '选择下载文件',
    inputLabel: '选择文件:（客户点击后将下载文件，系统将记录【下载文件】事件）',
    label: '下载文件',
  },
};

const idMap = {};
const randomId = (prefix) => prefix + parseInt(Math.random() * 1000 + 10);

const getRandomId = (prefix = 'default') => {
  let id = randomId(prefix);
  idMap[prefix] = idMap[prefix] || {};
  while (idMap[prefix][id]) {
    id = randomId(prefix);
  }

  idMap[prefix][id] = true;
  return id;
};

const generateLinkId = (salt = 'cl-link-item-') => getRandomId(salt);

let Pages, SourceContents, Events, Files;
export default class TrackingDialog extends Component {
  constructor(props) {
    super(props);

    const defaultEvent = props.defaultEvent || 'click_link_in_page';
    this.state = {
      name: '',
      hrefType: HERF_TYPE.LINK,
      showTrackSetting: false, //是否追踪链接
      openBlank: false, //是否在新页面打开
      href: '',
      phoneNumber: '',
      event: defaultEvent,
      defaultEvent: defaultEvent,
      selectedProps: [],
      pages: props.pages,
      displayText: props.displayText,
      tags: [],
      hrefTypes: ['link'],
      sourceContents: [],
      loading: true,
    };

    this.getPermission();
    this.getArgsFromTarget(props);
  }

  componentDidMount() {
    this.getPages();
    // this.fetchContentTagByContent();
    // this.getSourceContents();
    this.getFiles();
    this.getEvents();
  }

  getEvents = async () => {
    if (!Events) {
      const allEvents = await MetaService.events();
      const events = [];
      for (const item of allEvents) {
        if (item.groupName === 'c_events') {
          item.events &&
            item.events.map((e) => {
              if (e && e.isManual) {
                events.push({ event: e.name, name: e.label, props: e.props });
              }
            });
          break;
        }
      }

      Events = events;
    }

    this.setState({ events: Events, loading: false });
  };

  getSourceContents = () => {
    if (!SourceContents) {
      SourceContentService.sourceContent.loadAll().then((res) => {
        SourceContents = res.data.filter((d) => !d.isFolder);
        this.setState({
          sourceContents: SourceContents,
        });
      });
    } else {
      this.setState({
        sourceContents: SourceContents,
      });
    }
  };

  getArgsFromTarget = (props) => {
    const { wrapper, name, meta = {} } = props;
    const { href = '' } = meta;
    this.state.name = name;

    if (href) {
      // already set link
      if (href.indexOf('tel:') === 0) {
        this.state.hrefType = HERF_TYPE.TEL;
        this.state.phoneNumber = href.split('tel:')[1];
      } else if (href.indexOf('sms:') === 0) {
        this.state.hrefType = HERF_TYPE.SMS;
        this.state.phoneNumber = href.split('sms:')[1];
      } else if (href.indexOf('#section') === 0) {
        this.state.hrefType = HERF_TYPE.ANCHOR;
        this.state.href = href.split('#')[1];
      } else {
        const [url, variableList] = splitUrlAndParams(href);
        this.state.variableList = variableList;
        this.state.href = url;
      }

      this.state.openBlank = wrapper.target === '_blank';

      if (wrapper.id) {
        // already set meta info
        // meta info
        this.state.id = wrapper.id;
        this.state.name = wrapper.dataset.clName;
        this.state.event = wrapper.dataset.clEvent;
        this.state.showTrackSetting = true;

        if (this.state.event === 'file_download') {
          this.state.hrefType = HERF_TYPE.DOCUMENT;
          this.state.href = this.state.href.split('?')[0];
        }

        for (const link of meta) {
          if (wrapper.id === link.id) {
            this.state.tags = link.tag;
            this.state.eventMetaProps = link.props;
            this.state.selectedProps = link.props;
            break;
          }
        }
      }
    }
  };

  getPages = () => {
    if (!Pages) {
      // get all the pages
      DesignerService.list('desc', '-1').then((data) => {
        const pages = data.content.pages.reduce((pre, page) => {
          if (page.status === 'P') {
            pre.push({
              url: page.url,
              name: page.name,
              id: page.id,
            });
          }

          return pre;
        }, []);
        Pages = pages;
        this.setState({ pages });
        if (this.props.setPageList) {
          this.props.setPageList(pages);
        }
      });
    } else {
      this.setState({ pages: Pages });
    }
  };

  getPermission = async () => {
    const user = await UserService.userInfo();
    const { file_management } = user.featureMap;
    if (file_management) {
      const { hrefTypes } = this.state
      hrefTypes.push('document')
      this.setState({ hrefTypes })
    }
  };

  getFiles = async (query = '') => {
    const docs = await FileManagerService.list({ query, rows: 100 });
    if (!Files) {
      Files = docs.rows;
    } else {
      for (const doc of docs.rows) {
        if (!Files.find((d) => d.uuid === doc.uuid)) {
          Files.unshift(doc);
        }
      }
    }
    this.setState({ files: Files });
  };

  setContentTags = (tags) => this.setState({ tags });

  fetchContentTagByContent = () => {
    const { wrapper } = this.props;
    let tags = wrapper.getAttribute('data-cl-tag') || wrapper.getAttribute('tags'); // 兼容老数据
    if (tags) {
      tags = tags.split(',');
      this.setState({ tags });
    } else if (wrapper.id) {
      const data = {
        type: wrapper.dataset.clEvent,
        contentId: wrapper.id,
        contactId: location.search.toString().slice(6),
      };

      TagService.getContentTagByContent(data).then((res) => {
        this.setState({ tags: res });
      });
    }
  };

  onConfirm = async () => {
    const {
      wrap,
      unWrap,
      type = '',
      addMeta,
      updateMeta,
      trackMeta = true,
      delMeta,
      salt,
      onClose,
    } = this.props;
    const {
      id,
      event,
      showTrackSetting,
      openBlank,
      name = '',
      variableList,
      hrefType,
      displayText,
      phoneNumber,
      tags,
      selectedProps,
      sourceContents,
    } = this.state;
    let { href = '' } = this.state;
    if (href || phoneNumber) {
      const attrs = {};
      if (hrefType === HERF_TYPE.LINK) {
        if (!/^https?:\/\/.*/i.test(href)) {
          // if href type is link, and not start with http(s)://
          message.error('链接格式不正确! (请以http(s)://开头)');
          return true;
        }

        href = getFullHref(variableList, href);
      }

      if ((hrefType === HERF_TYPE.LINK && showTrackSetting) || hrefType === HERF_TYPE.DOCUMENT) {
        if (!event) {
          message.error('请选择自定义事件');
          return true;
        } else if (!name) {
          message.error('请输入事件名称');
          return true;
        }

        // add meta
        const meta = { id: id || generateLinkId(salt) };
        meta.name = name;
        meta.event = event;
        meta.props = selectedProps;

        if (hrefType !== HERF_TYPE.DOCUMENT) {
          if (sourceContents.length > 0 && selectedProps) {
            const contentNameItem = selectedProps.find((prop) => prop.name === 'contentName') || {};
            if (contentNameItem.value) {
              if (!sourceContents.find((item) => item.name === contentNameItem.value)) {
                const data = [{ name: contentNameItem.value, isSystem: false }];
                SourceContentService.createBatch(data);
              }
            }
          }
          meta.tag = tags;
          attrs['data-cl-tag'] = tags;
        }

        attrs.href = href;
        attrs.id = meta.id;
        attrs['data-cl-id'] = meta.id;
        attrs['data-cl-name'] = meta.name;
        attrs['data-cl-event'] = meta.event;
        attrs['data-cl-function'] = 'updateTrackProps';

        if (trackMeta) {
          attrs.class = `cl-link-tracked ${type}`;
        }
        if (updateMeta && addMeta) {
          id ? updateMeta(meta) : addMeta(meta);
        }
      } else {
        // add link
        if (hrefType === HERF_TYPE.TEL || hrefType === HERF_TYPE.SMS) {
          href = `${hrefType}:${phoneNumber}`;
        } else if (hrefType === HERF_TYPE.ANCHOR) {
          href = `#${href}`;
        }

        attrs.href = href;
        attrs['data-cl-tag'] = tags;

        if (trackMeta) {
          attrs.class = `cl-link-untracked ${type}`;
        }
      }

      if (openBlank && hrefType !== 'anchor') {
        attrs.target = '_blank';
      }

      const attrString = Object.keys(attrs)
        .map((key) => `${key}="${attrs[key]}"`)
        .join(' ');
      if (id && delMeta && !showTrackSetting) {
        delMeta(id);
      }

      wrap(attrString, { href: href, displayText, attrs });
    } else {
      if (unWrap) {
        // delete link
        if (id && delMeta) {
          delMeta(id);
        }

        unWrap();
      } else {
        message.error(`${HREF_TYPE_DESC[hrefType].label}不能为空`);
        return true;
      }
    }
    // onClose();
  };

  setHref = (url) => {
    const { variableList, hrefType } = this.state;
    const [href, variables] = splitUrlAndParams(url, variableList);
    const state = { href, variableList: variables };
    if (!href) {
      this.onClearInput();
    } else {
      if (hrefType === HERF_TYPE.DOCUMENT) {
        state.event = 'file_download';
        state.name = '文件下载';
      }

      this.setState(state);
    }
  };

  onShowTrackSettingChange = () =>
    this.setState({ showTrackSetting: !this.state.showTrackSetting });
  setPhoneNumber = (e) => this.setState({ phoneNumber: e.target.value });
  setDisplayText = (e) => this.setState({ displayText: e.target.value });
  setEvent = (state) => {
    const {
      name = this.state.name,
      event = this.state.event,
      selectedProps = this.state.selectedProps,
    } = state;
    this.setState({
      name,
      event,
      selectedProps,
    });
  };

  setOpenBlank = (e) => this.setState({ openBlank: e.target.checked });
  setVariableList = (variableList) => this.setState({ variableList });

  renderLinkSetting = () => {
    const {
      openBlank,
      href,
      variableList,
      defaultEvent,
      events,
      hrefType,
      eventMetaProps,
      name,
      event,
      tags,
      showTrackSetting,
    } = this.state;
    const { linkSettings = {} } = this.props;
    if (hrefType !== HERF_TYPE.LINK) {
      return null;
    }

    const setting = { track: true, openInNew: true, variable: true, ...linkSettings };

    const disabled = !href;

    return (
      <div>
        {setting.variable && (
          <LinkVariableSetting
            link={href}
            variables={variableList}
            onChange={this.setVariableList}
          />
        )}
      </div>
    );
  };

  changeHrefType = (hrefType) => {
    const state = {
      hrefType,
      href: '',
      phoneNumber: '',
    };

    if (hrefType === HERF_TYPE.LINK) {
      state.openBlank = false;
      state.showTrackSetting = false;
    }

    this.setState(state);
  };

  onClearInput = () => {
    this.setState({
      phoneNumber: '',
      href: '',
      showTrackSetting: false,
      openBlank: false,
      variableList: [],
    });
  };

  render() {
    const {
      pages,
      href,
      hrefTypes,
      hrefType,
      files,
      phoneNumber,
      displayText,
      loading,
    } = this.state;
    const { onClose, showSelection, displayTextEditable, anchorOptions } = this.props;
    if (loading) {
      return <Spin />;
    }

    let selectOptions;
    switch (hrefType) {
      case HERF_TYPE.LINK:
        selectOptions = {
          mode: 'combobox',
          optionValueKey: 'url',
          options: pages,
        };
        break;
      case HERF_TYPE.DOCUMENT:
        selectOptions = {
          optionValueKey: 'downloadUrl',
          optionLabelKey: 'name',
          options: files,
          onSearch: this.getFiles,
        };
        break;
      case HERF_TYPE.ANCHOR:
        selectOptions = {
          options: anchorOptions,
        };
    }

    return (
      <Modal
        title="链接设置"
        onCancel={onClose}
        cancelText="取消"
        onOk={this.onConfirm}
        okText="确定"
        className="tracking-dialog"
      >
        {hrefTypes.length > 1 && !loading && (
          <Row>
            {hrefTypes.length <= 4 ? (
              <RadioGroup onChange={(e) => this.changeHrefType(e.target.value)} value={hrefType}>
                {hrefTypes.map((type) => (
                  <Radio value={type}>{HREF_TYPE_DESC[type].label}</Radio>
                ))}
              </RadioGroup>
            ) : (
                <Select
                  style={{ width: '100%' }}
                  value={hrefType}
                  options={hrefTypes.map((t) => ({ id: t, label: HREF_TYPE_DESC[t].label }))}
                  onChange={this.changeHrefType}
                />
              )}
          </Row>
        )}
        {showSelection && (
          <div>
            {(displayTextEditable || displayText) && <Row>页面显示文字</Row>}
            {displayTextEditable ? (
              <Input value={displayText} onChange={this.setDisplayText} />
            ) : (
                <span>{displayText}</span>
              )}
          </div>
        )}
        <Row>{HREF_TYPE_DESC[hrefType].inputLabel}</Row>
        <Row type="flex" justify="space-between">
          <Col span={22}>
            {selectOptions ? (
              <Select
                style={{ width: '100%' }}
                key={hrefType}
                placeholder={HREF_TYPE_DESC[hrefType].inputHint}
                value={href}
                optionLabelKey="name"
                onChange={this.setHref}
                getPopupContainer={(triggerNode) => triggerNode.parentNode}
                {...selectOptions}
                loading={!selectOptions.options}
                options={selectOptions.options || []}
              />
            ) : (
                <Input
                  value={phoneNumber}
                  onChange={this.setPhoneNumber}
                  placeholder={HREF_TYPE_DESC[hrefType].inputHint}
                />
              )}
          </Col>
          <Button onClick={this.onClearInput} icon="close" shape="circle" />
        </Row>
        {this.renderLinkSetting()}
      </Modal>
    );
  }
}

TrackingDialog.propTypes = {
  name: PropTypes.string, // the event name
  wrap: PropTypes.func.isRequired, // when there is a meta or link for the target, will call this function.  eg: (attrs) => `<a ${attrs}>${target}</a>`
  unWrap: PropTypes.func, // when no meta and link, will call this function.
  wrapper: PropTypes.any.isRequired, // a pure dom node which is the parent of the target, if the wrapper is an <a/>, its attrs can contains  id, name, event,
  type: PropTypes.string, // can be img or ignore, this will be used to generate css class name,

  hrefTypes: PropTypes.array, // ['link', 'anchor', 'tel', 'sms'], default is  ['link']
  addMeta: PropTypes.func,
  updateMeta: PropTypes.func,
  delMeta: PropTypes.func,

  pages: PropTypes.array, // for link type select wechat pages
  setPageList: PropTypes.func, // for set props pages

  showSelection: PropTypes.bool, // where to show the selected text [ default: false]
  displayText: PropTypes.any, // set default display text
  displayTextEditable: PropTypes.bool, // whether display Text can be changed [ default: false]

  // short Line Mode = { cl_sr: '邮件', cl_ctnm: 'xxxx'}

  salt: PropTypes.string, // use as generate randomId,

  defaultEvent: PropTypes.string, // default is click_link_in_page
  linkSettings: PropTypes.object, // {track: [bool], openInNew: [bool], variable: [bool] }
};
