import { service } from '@convertlab/ui-common';
import { message } from 'antd';
import _ from 'lodash';
import { Component } from 'react';
const MetaService = service.meta.meta;
const LoyaltyService = service.app.loyalty;
const ListService = service.meta.list;
const CustomerService = service.user.customer;

export const SEARCH_TYPE = {
  query: 'query',
  filters: 'filters',
};

export default class GetCustomerList extends Component {
  constructor(props) {
    super(props);

    this.prefix = 'attr.';
    this.metaMap = {};
    this.dataSource = [];
    this.sinceId = null;
  }

  componentWillUnmount() {
    this.abortRunningRequest();
  }

  abortRunningRequest = () => {
    try {
      this.__request.abort();
      this.__requestTotal.abort();
    } catch (e) {}
  };

  getColProps = async () => {
    //获取所有的可展示的客户列
    let [meta, membershipEnabled] = await Promise.all([
      MetaService.customer.get(),
      LoyaltyService.loyaltyEnabled(),
    ]);

    if (meta.error) {
      message.error('获取客户meta信息失败');
      meta = { props: [] };
    }

    if (!membershipEnabled) {
      meta.props = meta.props.filter(
        (x) => x.name.indexOf('member') < 0 && x.name.indexOf('Member') < 0
      );
    }

    const notDisplayProps = ['displayName', 'dateCreated', 'idStr'];
    const columnMetas = meta.props.filter((m) => !~notDisplayProps.indexOf(m.name));
    columnMetas.push({ name: 'tags', label: '客户标签', type: 'Text' });

    columnMetas.map((m) => {
      m.key = m.isAttr ? `${this.prefix}${m.name}` : m.name;
      this.metaMap[m.name] = m;
    });

    return columnMetas;
  };

  getHeaders = (cols, metas) => {
    //格式化表格header数据
    return cols.reduce((pre, col) => {
      col = col.name || col;
      const realAttr = col.slice(0, 5) === this.prefix ? col.slice(5) : col;
      let meta;
      if (metas) {
        meta = metas.find((x) => x.name === (col.slice(0, 5) === 'attr.' ? col.slice(5) : col));
      } else {
        meta = this.metaMap[realAttr];
      }

      if (meta) {
        pre.push({
          name: col,
          type: meta.type || 'Text',
          label: meta.label,
          isAttr: meta.isAttr,
          meta: meta,
        });
      }
      return pre;
    }, []);
  };

  getFreezeCol = async () => {
    const res = await MetaService.customer.getCustomerListFreezeCol();
    if (res.error) return 3;
    return res.size;
  };

  getTheaderProps = async () => {
    //获取当前自定义的客户列表展示列
    const DEFAULT_COLs = ['mobile', 'dateCreated', 'stage'];
    const theaderRes = await MetaService.customer.getCustomerListCol();
    if (theaderRes.error) return;

    const theaderProps = theaderRes && theaderRes.length > 0 ? _.uniq(theaderRes) : DEFAULT_COLs;
    return theaderProps;
  };

  getData = async (type, params = {}, clearCache, ajaxList) => {
    if (params.select && params.select.split(',').find((c) => c === 'tags')) {
      let dataSource = await this.fetchData(type, params, clearCache, ajaxList);
      if (!dataSource) return dataSource;

      const customerIds = dataSource.map((item) => item.id);
      const tagRes = await CustomerService.getTagsByCustomerIds(customerIds);
      if (!tagRes.data) return dataSource;
      dataSource = dataSource.map((item) => {
        let tagItem = tagRes.data.find((t) => t.customer_id === item.id);
        if (tagItem) item.tags = tagItem.tags;
        return item;
      });
      return dataSource;
    } else {
      return this.fetchData(type, params, clearCache, ajaxList);
    }
  };

  fetchData = async (type, params = {}, clearCache, ajaxList) => {
    //获取客户列表数据
    if (clearCache) {
      this.sinceId = null;

      this.dataSource = [];
    }

    const { page = 1, rows = 10 } = params;
    const _params = {
      sinceId: this.sinceId,
      ...params,
      rows: rows * 5,
    };

    if (this.dataSource.length > page * rows) return false;

    if (type === SEARCH_TYPE.query) {
      if (ajaxList) this.__request = ajaxList(_params);
      else this.__request = CustomerService.quickQuery(_params);
    } else if (type === SEARCH_TYPE.filters) {
      this.abortRunningRequest();
      this.__request = ListService.preview(_params);
    }
    const dataRes = await this.__request;
    if (!dataRes || dataRes.error) {
      message.error('处理出错，请联系管理员');
      return [];
    }

    const _list = dataRes.rows || [];
    if (_list.length < 1) {
      if (type === SEARCH_TYPE.filters && params.isInteractive) {
        // if in filter mode, try isInteractive = false one more time
        await this.fetchData(type, { ...params, isInteractive: false }, false, ajaxList);
      }
      return this.dataSource;
    }

    this.sinceId = _list[_list.length - 1].id; //改变下一次请求起始点
    this.dataSource = this.dataSource.concat(_list);

    if (_list.length < rows) {
      // 数据不足一页 继续发请求
      await this.fetchData(type, params, false, ajaxList);
    }
    return this.dataSource;
  };

  getTotal = async (type, data, ajaxTotal) => {
    //获取表格对应的客户总数
    if (type === SEARCH_TYPE.query) {
      const params = {
        sinceId: this.sinceId,
        select: 'id',
        ...data,
      };
      if (ajaxTotal) {
        this.__requestTotal = ajaxTotal(params);
      } else {
        this.__requestTotal = CustomerService.quickCount(params);
      }
    } else {
      const params = {
        sinceId: this.sinceId,
        select: 'id',
        ...data,
      };
      this.__requestTotal = ListService.previewCount(params);
    }

    return await this.__requestTotal;
  };
}
