INSERT INTO xiaoshu.broadcast_setting (version, tenant_id, type, name, url, app_id, app_secret, audience_id_type,
                                       date_created, last_updated, auth_type, short_url_enable, plugin_version,
                                       build_send_text_in_plugin)
VALUES (1, 替换这里, 'email', '亿业', 'http://uow-email-adapter:18023', 'uow-email-adapter',
        'a1baba11b90c48d4b5556b298e8eebca', 'email', now(), now(), 'default', 1, 'v2', 1);

INSERT INTO xiaoshu.email_channel (version, tenant_id, name, from_name, alias_name, domain, provider, description,
                                   date_created, last_updated, api_user, api_key, c_type, email_type, type, status,
                                   reserved_channel_id, phone, broadcast_setting_id)
VALUES (1, 替换这里, '默认模板', 'info', 'info', 'edm.bmw.com.cn', 'plugin', null, now(), now(),
        'api_user', 'api_key', null, null, 'legacy', 'active', 0, null, 替换这里);

INSERT INTO xiaoshu.email_channel (version, tenant_id, name, from_name, alias_name, domain, provider, description,
                                   date_created, last_updated, api_user, api_key, c_type, email_type, type, status,
                                   reserved_channel_id, phone, broadcast_setting_id)
VALUES (1, 替换这里, '默认模板', 'service', 'service', 'updates.bmw.com.cn', 'plugin', null, now(), now(),
        'api_user', 'api_key', null, null, 'legacy', 'active', 0, null, 替换这里);

