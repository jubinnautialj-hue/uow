## CDP -> UOW 客户信息同步

### 1、新建挡板项目（uow-dangban）

```markdown
1、修改application.yml
    mybmw.host: https://mybmw25api-int.bmw-emall.cn/
    mybmw.host: ${mybmw_host:https://mybmw25api-int.bmw-emall.cn/}
    edit deploy uow-mybmw-push： mybmw_host:https://uow-dev-app.lingyue-digital.com/v1/e/uow-dangban/
    
1、https://mybmw25api-int.bmw-emall.cn/partner/notificationcenter/api/v1/notification/send_uow_notification
2、https://uow-dev-app.lingyue-digital.com/extension/uow-dangban/partner/notificationcenter/api/v1/notification/send_uow_notification
```