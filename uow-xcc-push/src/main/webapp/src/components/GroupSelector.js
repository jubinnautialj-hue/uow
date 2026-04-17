/**
 * Created by huangling on 21/2/2018.
 */
 import { Cascader, Col, Select } from '@convertlab/c-design';
 import React, { Component } from 'react';
 import Util from '../Util';
 
export default class GroupSelector extends Component {
   constructor(props) {
     super(props);
 
     this.state = this.getInitState();
   }
 
   componentWillReceiveProps(nextProps, nextContext) {
     if (!this.props.groupList && nextProps.groupList) {
       this.setState(this.getInitState(nextProps));
     }
   }
 
   getInitState = (props = this.props) => {
     const {
       groupList = [],
       groupId,
       labelKey = 'name',
       targetId,
       getItemList,
       targetAnyKey,
     } = props;
    
     let data;
 
     const path = [];
    //  if (targetId && targetId !== targetAnyKey) {
    //    // no group Id,
    //    data = Util.getCascadeData({
    //      targetId: targetId,
    //      groupList,
    //      itemList: getItemList(),
    //      hasUnlimited: false,
    //      labelKey,
    //      groupOnly: true,
    //    });
    //    data.cascadeValue.pop();
    //  } else {
       data = Util.getCascadeData({
         targetId: groupId,
         groupList,
         itemList: [],
         hasUnlimited: false,
         labelKey,
         groupOnly: true,
       });
    //  }
 
     data.cascadeValue.map((folderId, index) => {
       const group = groupList.find((g) => g.id == folderId);
       if (group) {
         path.push(group);
       } else if (folderId === '') {
         path.push({
           id: '',
           [labelKey]: index === 0 ? '全部' : '不限',
         });
       }
     });
 
     if (data.cascadeValue.length === 0 && data.cascadeOptions.length) {
       data.cascadeValue.push(data.cascadeOptions[0].value);
       path.push(data.cascadeOptions[0]);
     }
 
     return {
       groupValue: data.cascadeValue,
       path,
       groupOptions: data.cascadeOptions,
     };
   };
 
   onChange = (targetId, groupId, path, targetObj) => {
     const { labelKey = 'name' } = this.props;
     const pathLabel = path.map((p) => p[labelKey]).join('/');
     this.props.onChange(targetId, groupId, pathLabel, targetObj);
   };
 
   onGroupIdChange = (groupValue, path) => {
     const defaultTarget = { name: '--不限--' };
     this.setState({
       groupValue,
       path,
     });
 
     this.onChange(undefined, groupValue[groupValue.length - 1], path.concat(defaultTarget));
   };
 
   onTargetIdChange = (targetId, node) => {
     const { groupValue, path } = this.state;
     const { labelKey = 'name' } = this.props;
 
     if (!Array.isArray(node)) {
       node = [node];
     }
 
     this.onChange(
       targetId,
       groupValue[groupValue.length - 1],
       path.concat({ [labelKey]: node.map((n) => n.props.children).join(',') }),
       node[0] && node[0].props.data,
     );
   };
   render() {
     const {
       targetId,
       errorClass,
       alwaysAddUnlimited,
       placeholder,
       onTargetSearch,
       style,
       keepSelectKey = false,
       getContainer,
       getItemList,
       labelKey = 'name',
       targetSelectOptions = {},
       supportAny = true,
       disabled = false,
       className,
     } = this.props;
     const { groupValue, groupOptions, path } = this.state;
 
     let targetIdOptions = [];
     if (groupValue.length && groupValue.length === path.length && !targetSelectOptions.loading) {
       // data is selected and ready
       let index = groupValue.length - 1;
 
       targetIdOptions = getItemList(groupValue[index], path[index]);
       let showUnlimited = alwaysAddUnlimited;
       if (alwaysAddUnlimited === true) {
         showUnlimited = {
           excludeList: [-1],
         };
       }
 
       if (
         (groupValue[0] === '' && supportAny) || // 支持全部不限
         (showUnlimited && showUnlimited.excludeList.indexOf(groupValue[0]) === -1)
       ) {
         // 支持不限
         if (targetIdOptions.length === 0 || targetIdOptions[0].id) {
           targetIdOptions = [{ [labelKey]: '--不限--', id: '' }].concat(targetIdOptions);
         }
       }
     }
 
     // if it is loading, do not need change key
     //keepSelectKey: for search
     this.key =
       targetSelectOptions.loading || keepSelectKey
         ? this.key
         : `${groupValue.join('.')}.${targetIdOptions.length}.${
             targetIdOptions[0] && targetIdOptions[0].id
           }.${style}`;
     const selectOpt = {
       key: this.key,
       placeholder: placeholder || '请选择',
       value: targetId,
       className: `${targetId ? '' : errorClass} ${className}`,
       options: targetIdOptions,
       onChange: this.onTargetIdChange,
       onSearch: onTargetSearch,
       getPopupContainer: getContainer,
       disabled,
       showSearch: true,
       optionFilterProp: 'children',
       ...targetSelectOptions,
     };
     return (
       <>
         <Col span={12} style={{ paddingLeft: 0 }}>
           <Cascader
             className={`${groupValue.length ? '' : errorClass} ${className}`}
             onChange={this.onGroupIdChange}
             placeholder="请选择分组"
             showSearch
             notFoundContent="没有找到"
             options={groupOptions}
             value={groupValue}
             changeOnSelect
             getPopupContainer={getContainer}
             dropdownMatchSelectWidth={false}
             disabled={disabled}
           />
         </Col>
         <Col span={12}>
           <Select {...selectOpt}>
             {targetIdOptions?.map((option) => {
               const { optionTitleKey = labelKey, optionValueKey = 'id' } = targetSelectOptions;
 
               return (
                 <Select.Option
                   title={option[optionTitleKey]}
                   value={option[optionValueKey] || ''}
                   data={option}
                 >
                   {option[labelKey]}
                 </Select.Option>
               );
             })}
           </Select>
         </Col>
       </>
     );
   }
 }
 
 