import React from 'react';
import './NoCustomer.less';

export default ({ onShowCustomer }) => (
  <div className="inner-content">
    <div className="cl-panel">
      <div className="banner">
        <div className="error-img" />
        <div className="desc">对不起，客户不存在</div>
        {onShowCustomer && (
          <div className="desc">
            当前客户已经被合并到其它客户，请<a onClick={onShowCustomer}>点击查看</a>
          </div>
        )}
      </div>
    </div>
  </div>
);
