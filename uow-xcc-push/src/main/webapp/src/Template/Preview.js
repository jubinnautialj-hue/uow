import React, { Component } from 'react';
import './Preview.less';
import Context from './Context';
import { MailOutlined, PhoneOutlined } from '@ant-design/icons';
class Preview extends Component {
    static contextType = Context;

    constructor(props) {
        super(props);
        this.state = {
        };

    }

    render() {
        const { title, isCall, text, imgUrl, callValue, showDetail } = this.props;
        return <div className="push-preview">
            {
                showDetail && (
                    <div className="push-preview-list">
                        <div className="push-preview-list-header">
                            <span className="push-preview-list-notification">Notifications</span>
                            <span className="push-preview-list-time">15:20</span>
                        </div>
                        <div className="push-preview-item">
                            <div className="push-preview-item-info">
                                <span>Info</span>
                                <MailOutlined />
                            </div>
                            <div className="push-preview-item-main">
                                <div className="push-preview-item-title">{title}</div>
                                <div className="push-preview-item-content">{text}</div>
                            </div>
                        </div>
                    </div>
                )
            }
            <div className="push-preview-detail">
                <div className="push-preview-detail-header">
                    <span className="push-preview-detail-notification">Notifications</span>
                    <span className="push-preview-detail-time">15:20</span>
                </div>
                <div className="push-preview-detail-main">
                    <div className="push-preview-detail-text">
                        <div className="push-preview-detail-content">{text}</div>
                        {
                            isCall && (
                                <div className="push-preview-detail-phone">
                                    <PhoneOutlined />
                                    {callValue}
                                </div>
                            )
                        }
                    </div>
                    <div className="push-preview-detail-img">
                        {imgUrl && <img src={imgUrl} />}
                    </div>
                </div>
            </div>
        </div>
    }
}

export default Preview;
