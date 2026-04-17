import React, { Component } from 'react';
import './Preview.less';
import Context from './Context';
import { Button } from 'antd';
// var TrackingDialog = require('@convertlab/ui-common').dialog.TrackingDialog;
// import TrackingDialog from './TrackingDialog';
// var InsertVariableDialog = require('@convertlab/ui-common').dialog.InsertVariableDialog;
// import { SortableContainer, SortableElement } from 'react-sortable-hoc';
// import arrayMove from 'array-move';


const replaceAll = (str, pattern, replacement) => {
    let start = str.indexOf(pattern);
    while (start != -1) {
        str = str.slice(0, start) + str.slice(start).replace(pattern, replacement);
        start = str.indexOf(pattern, start + replacement.length);
    }
    return str;
};

const getURLFromShortLink = (href, source, contentName) => {
    try {
        const link = new URL(href);
        const search = [];

        let addSource = !!source,
            addContentName = !!contentName;
        link.search
            .slice(1)
            .split('&')
            .forEach((q) => {
                if (q) {
                    const [key, value] = q.split('=');

                    if (key === 'cl_sr') {
                        addSource = false;
                    } else if (key === 'cl_ctnm') {
                        addContentName = false;
                    }

                    if (value.startsWith('${') && value.endsWith('}')) {
                        search.push(`${key}=\$${value}`);
                    } else {
                        search.push(q);
                    }
                }
            });

        if (addSource) {
            search.push(source);
        }

        if (addContentName) {
            search.push(contentName);
        }

        link.search = search.join('&');

        href = decodeURI(link.href);
    } catch (e) {
        console.log('getURLFromShortLink failed, ', e);
        // href is not valid, ignore
    }

    return href;
};

const RegExps = {
    shortLink: new RegExp(`((?:https?|ftp|file):\/\/[-A-Z0-9+&@#\/%?=~_|!:,.;\\$\\{\\}]*[-A-Z0-9+&@#\/%=~_\\$\\{\\}])`, 'i'),
    notShortLink: new RegExp(`\\$\\{([^@}]+?)!(&quot;|"|')([^}]*?)(&quot;|"|')\\}`, 'g'),
};

const getSMSContentHTML = (text, meta) => {
    const { href = '' } = meta || {};
    const hasUrl = href ? (text.indexOf(href) > -1) : false;

    if (hasUrl) {
        text = text.replace(href, `<span url="${href}" class="editAttr" modal="isLink" contenteditable="false">${decodeURI(href)}</span>`);
    }

    const variables = text.match(RegExps.notShortLink);
    let variablesCount = 0;

    if (variables) {
        variablesCount = variables.length;
        variables.forEach((prop) => {
            text = replaceAll(text, prop, `<span class="editAttr" modal="isProp" contenteditable="false">${prop}</span>`);
        });
    }
    return { hasUrl, html: text, variablesCount };
};


class Preview extends Component {
    static contextType = Context;

    constructor(props) {
        super(props);
        this.state = {
            editing: undefined,
            deleting: undefined,
            dragging: false,
            hasUrl: false,
            varsModal: true
        };

    }


    onEditClick = (e) => {
        let inputDOM = e.target;
        this.setState({ inputDOM, modal: inputDOM.getAttribute("modal") });
    }

    buttonContent = () => {

    }

    render() {
        const { bannerFileTitle, bannerFileContent, fileUrl, actions, actionLayout } = this.props;
        
        return <div className="modal-phone">
            <div className="screen">
                <div className="modal-img">
                    {fileUrl && <img src={fileUrl} />}
                </div>
                <div className="modal-main">
                    <div className="modal-main-title">{bannerFileTitle}</div>
                    <div className="modal-main-content">{bannerFileContent}</div>
                </div>
                <div className={actionLayout === 'vertical' ? `modal-buttons vertical-button` : `modal-buttons`}>
                    {actions.map((action, index) => {
                        return action.title && <Button>{action.title}</Button>
                    })}
                </div>
            </div>
        </div>;
    }
}

export default Preview;
