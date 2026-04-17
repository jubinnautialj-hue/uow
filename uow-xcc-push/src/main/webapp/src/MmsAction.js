import React from 'react';
import { Card } from 'antd';
import Base from './Base';
import './Action.less';
import { LabelRow } from '@convertlab/uilib';
import { filter } from '@convertlab/ui-common';
import EventFilter from './components/DataFilter';
import Preview from './Template/Preview';
import GroupSelector from './components/GroupSelector';
import FolderService from './services/list';
import MmsService from "./services/mms";
const { getMetas } = filter.waitData;
const { PropNameSelector } = filter.Widgets;
const { Util } = filter;
const UNSUPPORTED_PROPS = [
  'tenantId',
  'customerId',
  'targetId',
  'targetName',
  'pageId',
  'group',
  'context',
  'isUpdate',
  'debug',
  'dealHeader',
  'dealLines',
];
export default class MmsAction extends Base {
  constructor() {
    super();
  }
  componentWillMount() {
    this.state = {
      metas: {},
      metasReady: false,
      options: [],
      propName: '',
      propTable: undefined,
      filter: undefined,
      categories: undefined,
      templates: [],
      groupId: '',
      template: '',
      templateInfo: {},
      event: '',
      eventFilter: {}
    };
    this.getFilterData();
    this.getFolderInfo();
    this.getTemplateLists();
  }

  getFolderInfo = () => {
    FolderService.list('xcc').then((res) => {
      this.setState({ groupList: res });
    });
  }

  onInit = (actionBody) => {

    if (Object.keys(actionBody).length === 0) {
      console.log('no actionBody')
      this.setState({
      }, () => {
        this.initData();
      });
    } else {
      console.log('have actionBody', actionBody)
      this.setState({
      }, () => {
        this.initData(actionBody);
      });
    }
  };

  onConfirm = () => {
    const { template, event, propName, groupId, templateInfo, eventFilter, options } = this.state;
    if (!event || !propName) {
      return {
        error: {
          type: 'error',
          message: '请选择发送对象'
        }
      };
    }

    if (!templateInfo.title) {
      return {
        error: {
          type: 'error',
          message: '请选择xCC Push'
        }
      };
    }
    const eventName = `event.${event}.${propName}`;
    return {
      actionBody: {
        tenantId: "${tenantId!\"\"}",
        customerId: "${id!\"\"}",
        flowId: "${flowId!\"\"}",
        campaignTemplateId: template,
        vin: `\${${eventName}!\"\"}`,
        groupId: groupId,
        templateInfo: templateInfo,
        propName: propName,
        eventFilter: eventFilter,
        options: options,
        event: event
      }
    };
  };

  initData = actionBody => {
    if (actionBody) {
      this.setState({
        template: actionBody.campaignTemplateId,
        event: actionBody.vin,
        groupId: actionBody.groupId,
        templateInfo: actionBody.templateInfo || {},
        propName: actionBody.propName || '',
        eventFilter: actionBody.eventFilter,
        options: actionBody.options || [],
        event: actionBody.event || ''
      });
    }
  }


  getTemplateLists = () => {
    MmsService.templateList("", 1, -1, 9999, 'flow', 'ACTIVE').then(res => {
      this.setState({
        templates: res.data.rows
      });
    })
  }

  onFilterEventsChange = (filterEvents) => {
    this.setState({ filterEvents, currentPage: 1 }, this.getData);
  };

  changeEvent = (event, filter) => {
    if (filter) {
      const eventObj = this.state.metas.eventMetas[filter.property];
      const { options } = this.getOptions(filter.property, eventObj);
      this.setState({
        options,
        filter,
        eventFilter: filter,
        propName: '',
        event: event
      })
    }
  }

  onChangePropNameSelect = (propName) => {
    this.setState({ propName });
  }

  getItemList = (groupId, folder) => {
    const { templates } = this.state;
    let options = [];
    if (groupId) {
      const keyMap = {};
      folder.contents.map((id) => (keyMap[id] = true));
      options = templates.filter((template) => keyMap[template.id]);
    } else {
      options = templates;
    }
    options.forEach(item => item.name = item.title);
    return options;
  }

  getOptions = (property, event, value) => {
    let options = [];
    let dataValue = value;
    let table;
    if (property === 'make_order') {
      options = event.props.filter((item) => item.value !== 'item');
      if (value) {
        options.find((item) =>
          item.children.find((c) => {
            if (c.value === value[1]) {
              dataValue = c.value;
              table = c.table;
              return true;
            }
          }),
        );
      }
    } else {
      options = event.props.filter((p) => p.showInFilter);
    }
    return {
      options: options.map((option) => {
        if (UNSUPPORTED_PROPS.indexOf(option.column) > -1) {
          return {
            ...option,
            disabled: true,
          };
        } else {
          return option;
        }
      }),
      dataValue,
      table,
    };
  };

  async getFilterData() {
    const metas = await getMetas();
    // in case of category changed
    const groupCategory = Util.getFilterCategoryData({
      categoryKeys: 'customer.events',
      metas: { ...metas },
      filterKey: 'showInFlow',
    });
    const [property, ...value] = this.state.propName.split('.');
    if (property) {
      const event = metas.eventMetas[this.state.event];
      const filter = {
        category: event.category,
        property: property,
      };
      const { options, dataValue, table } = this.getOptions(property, event, value);
      this.setState({
        propName: this.state.propName || dataValue,
        propTable: table,
        filter,
        options
      })

    }
    this.setState({
      categories: groupCategory,
      metas: metas,
      metasReady: true
    })
  }

  render() {
    const { templateInfo, template, groupId, groupList, propName, options, metas, metasReady, eventFilter } = this.state;
    return (
      <div className="plugin_action">
        <div><span style={{ color: 'red' }}>*</span>发送对象</div>
        {metasReady && <EventFilter metas={metas} onChange={this.changeEvent} isUdoData={false} filter={eventFilter} />}
        <PropNameSelector
          className="plugin_action_prop_select"
          options={options}
          onChange={this.onChangePropNameSelect}
          value={propName}
        />
        <div className="plugin_action_vin_tip">定位事件中的VIN码，用于发送XCC消息</div>
        <div><span style={{ color: 'red' }}>*</span>xCC Push</div>
        <LabelRow title="">
          <GroupSelector
            getItemList={this.getItemList}
            groupList={groupList}
            groupId={groupId}
            targetId={template}
            onChange={(targetId = '', groupId) => {
              const templateId = targetId ? parseInt(targetId) : undefined;
              const templateInfo = this.state.templates.filter(item => item.id === templateId);
              this.setState({ template: templateId, groupId: groupId, templateInfo: templateInfo[0] || {} });
            }}
            alwaysAddUnlimited={false}
            supportAny={false}
          />
        </LabelRow>
        <LabelRow title="消息预览" className="cl-form-item-first-line-input">
          <Card
            className={'cl-card-hoverable'}
            bodyStyle={{ padding: 0 }}
          >
            {templateInfo.title && <Preview title={templateInfo.title} text={templateInfo.text} imgUrl={templateInfo.imgUrl} callValue={templateInfo.callValue} isCall={templateInfo.isCall} showDetail={false} />}
          </Card>
        </LabelRow>
      </div>
    );
  }
}
