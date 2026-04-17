/**
 * Created by huangling on 10/4/2018.
 */

import { Avatar, Icon, message, Table, Tooltip } from '@convertlab/c-design';
import { customer, service } from '@convertlab/ui-common';
import moment from 'moment';
import React, { Component } from 'react';
import { getLabelForId, renderColumn } from '../../utils';

const CustomerService = service.user.customer;
const Dict = customer.setting.dict;

const mergeTableCellClassPrefix = 'cl-merge-table-cell';
const CheckableCell = (props) => {
  const classes = ['target'];
  const { readOnly, checked, onClick, children } = props;
  if (readOnly) {
    classes.push('readOnly');
  }
  if (checked) {
    classes.push('checked');
  }

  return (
    <div
      className={classes.map((clazz) => `${mergeTableCellClassPrefix}-${clazz}`).join(' ')}
      onClick={readOnly ? undefined : onClick}
    >
      {children}
      <Icon type="check-circle" />
    </div>
  );
};

export default class MergeGroup extends Component {
  componentWillMount() {
    this.state = this.initState();
  }

  componentDidMount() {
    this.getData();
    this.getColumn();
  }

  componentWillReceiveProps(nextProps) {
    if (nextProps.group.customerIds !== this.props.group.customerIds) {
      this.state = this.initState();
      this.getData(nextProps);
    }
  }

  initState = () => {
    return {
      loading: true,
      rows: [],
      finalCustomer: {},
      selectedCustomer: [],
      sameValueMap: {},
      identityMap: {},
      showIdentity: true,
    };
  };

  getData = (props = this.props) => {
    const {
      group: { customerIds },
    } = props;

    const customerList = customerIds.split(',');

    CustomerService.merge
      .getCustomers(customerList)
      .then((result) => {
        if (result) {
          const sameValueMap = {};
          const rowMap = {};

          const identityMap = {};
          const customerMap = {};
          result.map((customerData) => {
            const { customer, cics } = customerData;
            if (customer.attr) {
              Object.keys(customer.attr).map((key) => {
                customer[`attr.${key}`] = customer.attr[key];
              });
            } else {
              customer.attr = {};
            }

            Object.keys(customer).map((key) => {
              if (!rowMap[key]) {
                rowMap[key] = [];
              }

              rowMap[key].push(customer[key]);
            });
            customerMap[customer.id] = customer;
            this.getIdentity(cics, customer.id, identityMap);
          });

          const keys = [];
          Object.keys(rowMap).map((key) => {
            if (rowMap[key].find((v) => v !== rowMap[key][0]) === undefined) {
              sameValueMap[key] = true;
            }
            keys.push(key);
          });

          const orderedCustomer = [];
          const orderArr = ['identity_membershipId', 'identity_wechat', 'identity_wechat-unionid'];

          orderArr.map((key) => {
            if (identityMap[key]) {
              Object.keys(identityMap[key].value).map((id) => {
                const customer = customerMap[id];
                if (customer) {
                  orderedCustomer.push(customer);
                  delete customerMap[id];
                }
              });
            }
          });

          const finalCustomers = orderedCustomer.concat(Object.values(customerMap));

          getLabelForId(keys, finalCustomers, (rows) => this.setState({ rows }));

          this.setState({
            rows: finalCustomers,
            sameValueMap,
            loading: false,
            identityMap,
            showIdentity: Object.keys(identityMap).length > 0,
          });
        } else {
          this.setState({ loading: false });
        }
      })
      .fail(() => {
        this.setState({ loading: false });
      });
  };

  getIdentity = (identities, id, identityMap) => {
    const { pubAccountMap, identityDefMap } = this.props;
    if (identities.length > 0) {
      identities.map((identity) => {
        const { channelId, type } = identity;

        if (type === 'wechat' && pubAccountMap[channelId]) {
          identity.displayName = pubAccountMap[channelId].name;
        }

        const key = 'identity_' + type;
        if (!identityMap[key]) {
          identityMap[key] = {
            label: identityDefMap[type] ? identityDefMap[type].label : type,
            value: { [id]: [identity] },
          };
        } else {
          if (identityMap[key].value[id]) {
            identityMap[key].value[id].push(identity);
          } else {
            identityMap[key].value[id] = [identity];
          }
        }
      });
    }
  };

  isDuplicated = (selectedRows) => {
    const selectedMap = {};
    selectedRows.map((r) => (selectedMap[r.id] = r));

    const { identityMap } = this.state;
    let identityDuplicated = false;
    Object.keys(identityMap).find((key) => {
      const ids = Object.keys(identityMap[key].value);
      if (ids.filter((id) => selectedMap[id]).length > 1) {
        // more than 1 customer has same identity
        identityDuplicated = identityMap[key].label;
        return true;
      }
    });

    if (identityDuplicated) {
      message.error(`客户身份[${identityDuplicated}]冲突`);
      return true;
    }
  };

  onSelectProp = (key, id) => {
    if (this.props.readOnly) {
      return;
    }

    const { selectedCustomer } = this.state;
    if (selectedCustomer.indexOf(id) === -1) {
      if (this.isDuplicated(selectedCustomer.map((s) => ({ id: s.id })).concat(id))) {
        return;
      }
      selectedCustomer.push(id);
    }

    this.setState({
      finalCustomer: {
        ...this.state.finalCustomer,
        [key]: id,
      },
      selectedCustomer,
    });
  };

  getFinalCustomer = (record, selected, selectedRows) => {
    const { finalCustomer } = this.state;

    if (this.isDuplicated(selectedRows)) {
      return;
    }

    Object.keys(record).map((key) => {
      if (selected) {
        // select customer, select the props which is :
        // not already selected
        // not empty
        const value = record[key];
        if (!finalCustomer[key] && value !== null && value !== undefined && value !== '') {
          finalCustomer[key] = record.id;
        }
      } else {
        // cancel select customer, cancel selected props
        if (finalCustomer[key] === record.id) {
          finalCustomer[key] = '';
        }
      }
    });

    return finalCustomer;
  };

  onSelectAll = (selected, rows, selectedRows) => {
    if (selected) {
      const canNotAdd = selectedRows.find((record) => {
        const finalCustomer = this.getFinalCustomer(record, selected, rows);
        if (finalCustomer) {
          this.state.finalCustomer = finalCustomer;
        } else {
          return true;
        }
      });

      if (!canNotAdd) {
        this.setState({
          selectedCustomer: rows.map((s) => s.id),
        });
      }
    } else {
      this.deSelectAll();
    }
  };

  onSelectCustomer = (record, selected, selectedRows) => {
    const finalCustomer = this.getFinalCustomer(record, selected, selectedRows);
    if (!finalCustomer) {
      return;
    }

    this.setState({
      selectedCustomer: selectedRows.map((d) => d.id),
      finalCustomer,
    });
  };

  onShowAllChange = () => this.setState({ showAll: !this.state.showAll });
  onShowIdentityChange = () => this.setState({ showIdentity: !this.state.showIdentity });

  getColumn = () => {
    const { metaMap, readOnly } = this.props;
    const { showAll, rows, sameValueMap, showIdentity, identityMap, finalCustomer } = this.state;
    const columns = [];
    const data = rows[0] || {};

    Object.keys(data).map((key) => {
      if (showAll || !sameValueMap[key]) {
        columns.push(key);
      }
    });

    const result = [
      {
        title: '',
        fixed: 'left',
        key: 'empty',
        className: 'cl-table-empty',
        dataIndex: 'empty',
      },
      {
        title: '客户属性',
        className: 'border-bottom',
        children: [],
      },
    ];

    const cellClassName = readOnly ? '' : 'cl-merge-table-cell';
    if (columns.length > 0) {
      columns.map((key) => {
        let attr = key;
        if (key.indexOf('attr.') === 0) {
          attr = key.slice(5);
        }

        if (metaMap[attr]) {
          let mustBeMember = false; // if any one is member, merge result is member

          result[1].children.push({
            title: metaMap[attr].label,
            className: cellClassName,
            key: key,
            dataIndex: key,
            render: (_record, record, index) => {
              let value;
              if (key === 'img') {
                value = <Avatar src={record.img} size="small" />;
              } else if (key === 'dateJoin') {
                value = moment(record[attr]).format('YYYY-MM-DD HH:mm:ss');
              } else {
                value = renderColumn({
                  key: key,
                  record: record,
                  type: metaMap[attr].type,
                  lists: Dict,
                });
              }

              if (!mustBeMember && key === 'isMember' && record.isMember) {
                mustBeMember = true;
                finalCustomer[key] = record.id;
              }

              const checked = finalCustomer[key] === record.id;

              return (
                <CheckableCell
                  readOnly={readOnly || mustBeMember}
                  key={key}
                  onClick={() => this.onSelectProp(key, record.id, index)}
                  checked={checked}
                >
                  {value}
                </CheckableCell>
              );
            },
          });
        }
      });

      if (showIdentity) {
        const identityColumn = {
          title: '客户身份',
          fixed: 'right',
          className: 'border-bottom',
          children: [],
        };

        Object.keys(identityMap).map((type) => {
          identityColumn.children.push({
            title: identityMap[type].label,
            width: 100,
            key: type,
            dataIndex: type,
            render: (_record, record) => {
              const identities = identityMap[type].value[record.id];
              if (identities) {
                let isShort = true;
                const title = (
                  <div>
                    {identities.map((identity, i) => {
                      const text = `${identity.value}${
                        identity.displayName ? `(${identity.displayName})` : ''
                      }`;
                      if (isShort && identity.value.length > 11) {
                        isShort = false;
                      }

                      return (
                        <div
                          key={i}
                          className={`one-line ${identities.length > 1 ? 'list-item' : ''}`}
                        >
                          {text}
                        </div>
                      );
                    })}
                  </div>
                );

                if (isShort) {
                  return title;
                } else {
                  return <Tooltip title={title}>{title}</Tooltip>;
                }
              } else {
                return null;
              }
            },
          });
        });

        result.push(identityColumn);
      }
    }

    return result;
  };

  merge = () => {
    this.setState({ loading: true });
    const { group } = this.props;
    const { selectedCustomer, finalCustomer, rows } = this.state;

    const customerMap = {};
    const indexMap = {};
    rows.map((r, i) => (indexMap[r.id] = i));
    let minIndex = indexMap[selectedCustomer[0]];

    selectedCustomer.map((id) => {
      minIndex = Math.min(minIndex, indexMap[id]);
      customerMap[id] = rows[indexMap[id]];
    });

    const reserveCustomer = rows[minIndex];

    const mergeRules = { attr: {} };
    Object.keys(finalCustomer).map((key) => {
      if (key !== 'attr') {
        if (finalCustomer[key] && finalCustomer[key] !== reserveCustomer.id) {
          const value = customerMap[finalCustomer[key]][key];
          let attr = key,
            mergeObj = mergeRules;
          if (key.indexOf('attr.') === 0) {
            attr = key.slice(5);
            mergeObj = mergeRules.attr;
          }

          if (value !== reserveCustomer[attr]) {
            mergeObj[attr] = value;
          }
        }
      }
    });

    const data = {
      reserveCustomerId: reserveCustomer.id,
      mergeCustomerIds: selectedCustomer.join(','),
      mergeRules,
    };

    CustomerService.merge.mergeGroup(group.id, data).then(() => {
      this.props.onFinish();
    });
  };

  deSelectAll = () => {
    this.setState({
      selectedCustomer: [],
      finalCustomer: {},
    });
  };

  render() {
    const {
      showAll,
      rows,
      sameValueMap,
      selectedCustomer,
      loading,
      showIdentity,
      identityMap,
    } = this.state;
    const { readOnly } = this.props;
    const data = showAll
      ? rows
      : rows.map((c) => {
          const customer = {};
          Object.keys(c).map((key) => {
            if (!sameValueMap[key]) {
              customer[key] = c[key];
            }
          });
          return customer;
        });

    return (
      <Table
        style={{ marginTop: 20 }}
        rowKey="id"
        loading={loading}
        scroll={{ x: 'max-content' }}
        pagination={data.length > 10}
        dataSource={data}
        columns={this.getColumn()}
        tableActions={[
          Object.keys(identityMap).length > 0 && {
            icon: showIdentity ? 'eye-invisible' : 'eye',
            onClick: this.onShowIdentityChange,
            text: `${showIdentity ? '隐藏' : '显示'}客户身份`,
          },
          {
            icon: showAll ? 'eye-invisible' : 'eye',
            onClick: this.onShowAllChange,
            text: `${showAll ? '隐藏' : '显示'}相同的属性值`,
          },
        ]}
        rowSelection={
          !readOnly && {
            selectedRowKeys: selectedCustomer,
            onSelect: this.onSelectCustomer,
            onSelectAll: this.onSelectAll,
            onSelectInvert: this.onSelectInvert,
            rowActions: [
              {
                icon: 'cl:hebing',
                onClick: this.merge,
                text: '合并客户',
                disabled: selectedCustomer.length <= 1,
              },
            ],
          }
        }
      />
    );
  }
}
