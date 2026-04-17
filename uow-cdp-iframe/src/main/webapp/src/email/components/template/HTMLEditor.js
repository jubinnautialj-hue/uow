import $ from 'jquery';
import React, { useEffect, useRef } from 'react';
import { formatLinkHref, getURLFromShortLink } from '../../actions/email';
import { DIALOG_TYPE, filterXss } from '../../constants/index';
import './HTMLEditor.less';
export const EMAIL_EDITOR_ID = 'cl-email-editor';

const defaultToolbarGroups = [
  { name: 'clipboard', groups: ['clipboard', 'undo'] },
  { name: 'editing', groups: ['find', 'selection', 'spellchecker'] },
  { name: 'links', groups: ['links'] },
  { name: 'insert' },
  { name: 'forms' },
  // { name: 'tools' },
  { name: 'document', groups: ['mode', 'document', 'doctools'] },
  { name: 'others' },
  { name: 'basicstyles', groups: ['basicstyles', 'cleanup'] },
  { name: 'paragraph', groups: ['list', 'indent', 'blocks', 'align', 'bidi'] },
  { name: 'styles' },
  { name: 'colors' },
];

export default function HTMLEditor({
  showDialog,
  rights,
  content,
  name,
  onChange,
  toolbarGroups = defaultToolbarGroups,
  displayType = 'replace',
  style,
  links,
}) {
  const ckeditor = useRef();
  function updateLink(link) {
    for (const l of links) {
      if (l.id === link.id) {
        Object.assign(l, link);
        break;
      }
    }
  }

  function delLink(link) {
    const index = links.findIndex((l) => l.id === link.id);
    links.splice(index, 1);
  }

  function onHtmlChange() {
    // ckeditor.current.updateElement();
    // const data = ckeditor.current.element.getHtml() || '';
    const data = ckeditor.current.getData() || '';
    const div = document.createElement('div');
    div.innerHTML = data;
    onChange(div.innerHTML);
  }

  function initCkeditor() {
    delete CKEDITOR.plugins.registered.addMeta;
    delete CKEDITOR.plugins.registered.addProps;

    CKEDITOR.plugins.add('addProps', {
      requires: 'widget',
      init: function (editor) {
        editor.widgets.add('addProps', {
          button: '添加客户属性',
          template: '<span isProps></span>',
          upcast: function (element) {
            return element.attributes.isprops !== undefined;
          },
          edit: function (command) {
            command.stop();
            // default behavior will replace the selected text;
            const enabledTypes = [
              rights.isMember && 'membership',
              'customer',
              'campaign',
              'value_tag',
              'event',
              rights.goods && 'goods',
            ];
            showDialog(DIALOG_TYPE.CUSTOMER_PROPS, {
              insert: (text) => {
                this.element.$.innerText = text;
                editor.insertHtml(this.element.$.outerHTML);
                onHtmlChange();
              },
              wrapper: this.element.$.innerText && this.element.$,
              enabledTypes,
            });
          },
        });

        editor.ui.addButton('addProps', {
          label: '属性',
          command: 'addProps',
          toolbar: 'links, 0',
        });
      },
    });

    const isElementImage = (element) => {
      if (!element) {
        return;
      }

      let isImage = false;
      let wrapper = element;

      if (element.getName() === 'img') {
        // if new created, this element is Image
        if (element.getParent().getName() === 'a') {
          wrapper = element.getParent();
        }
        isImage = true;
      } else if (
        element.getName() === 'a' &&
        element.getFirst() &&
        element.getFirst().getName &&
        element.getFirst().getName() === 'img'
      ) {
        // if the element is addMeta widget and contains image
        isImage = true;
      }

      if (isImage) {
        return {
          isImage,
          wrapper,
        };
      }
    };

    CKEDITOR.plugins.add('addMeta', {
      requires: 'widget',
      init: function (editor) {
        editor.widgets.add('addMeta', {
          button: '埋点或链接',
          template: '<a></a>',
          editables: {
            header: 'h1',
            content: {
              selector: 'p',
            },
          },
          upcast: function (element) {
            return element.name === 'a';
          },
          edit: function (command) {
            command.stop();
            // default behavior will replace the selected text;
            const selection = editor.getSelection();

            // if the element is addMeta widget
            // or new created, and the element is Image
            const { isImage, wrapper } = isElementImage(this.element) ||
              isElementImage(selection.getSelectedElement()) || { wrapper: this.element };

            // for later use
            const isImageWithLink = isImage && wrapper.getName() === 'a' && !this.isReady();

            const displayText = wrapper.getText() || selection.getSelectedText();

            const selectedElement =
              selection.getNative()?.focusNode?.nodeName === '#text'
                ? selection.getNative()?.focusNode?.parentNode
                : selection.getNative()?.focusNode;
            const originalStyle = selectedElement?.style?.cssText;

            // handle old data, delete this after a year, now is 2020/09/07
            if (wrapper.$.id) {
              const prefix = 'surl';
              const formatId = (id) => (id.startsWith(prefix) ? id : `${prefix}${id}`);
              wrapper.$.id = formatId(wrapper.$.id);
              wrapper.$.setAttribute('data-cl-id', formatId(wrapper.$.getAttribute('data-cl-id')));
            }
            // end of delete

            showDialog(DIALOG_TYPE.TRACKING, {
              showSelection: !isImage,
              displayTextEditable: !isImage,
              enableTag: true,
              displayText,
              salt: 'surle' + new Date().getTime(),
              defaultEvent: 'click_link_in_email',
              meta: links,
              updateMeta: updateLink,
              addMeta: (link) => links.push(link),
              delMeta: delLink,
              wrapper: wrapper.$,
              unWrap: () => {
                this.destroy();

                const style = new CKEDITOR.style({
                  element: 'a',
                  type: CKEDITOR.STYLE_INLINE,
                  alwaysRemoveElement: 1,
                });

                editor.removeStyle(style);
                onHtmlChange();
              },
              wrap: (attr, { href, displayText, attrs }) => {
                displayText = displayText || href;
                if (wrapper.getName() === 'a') {
                  if (isImageWithLink) {
                    // fix problem: if element is a image with link (created by image widget)
                    // but not addMeta widget
                    // after wrap it will always has 3 links
                    this.element.setAttributes(attrs);
                    this.element.$.innerHTML = wrapper.$.innerHTML;
                    editor.insertHtml(this.element.$.outerHTML);
                  } else {
                    // init classes
                    wrapper.$.dataset.ckeWidgetData = '%7B%22classes%22%3Anull%7D';
                    [
                      'data-cl-tag',
                      'href',
                      'id',
                      'data-cl-id',
                      'data-cl-name',
                      'data-cl-event',
                      'class',
                      'target',
                    ].map((key) => {
                      wrapper.removeAttribute(key);
                    });
                    wrapper.setAttributes(attrs);
                    if (originalStyle) wrapper.setAttribute('style', originalStyle);
                    wrapper.setAttribute('data-cke-saved-href', attrs.href);
                    if (!isImage) {
                      try {
                        // in case a tag contains span
                        wrapper.setHtml($(wrapper.getHtml()).text(displayText)[0].outerHTML);
                      } catch (e) {
                        wrapper.setText(displayText);
                      }
                    }
                    editor.insertHtml(wrapper.$.outerHTML);
                  }
                } else {
                  // todo seems can not go here
                  editor.insertHtml(
                    `<a ${attr}>${isImage ? wrapper.$.outerHTML : displayText}</a>`
                  );
                }

                onHtmlChange();
              },
            });
          },
        });
        editor.ui.addButton('Link', {
          label: '埋点或链接',
          command: 'addMeta',
          toolbar: 'links, 1',
        });
      },
    });

    ckeditor.current = CKEDITOR[displayType](EMAIL_EDITOR_ID, {
      extraPlugins: 'addMeta,addProps',
      removePlugins: 'resize,',
      toolbarGroups: toolbarGroups,
      language: 'zh-cn',
      allowedContent: true,
      width: '100%',
      enterMode: CKEDITOR.ENTER_BR,
      startupFocus: true,
      on: {
        instanceReady: (evt) => {
          const editor = evt.editor;

          editor.on('change', onHtmlChange);
        },
      },
      fontFamily: {
        options: [
          'default',
          'Ubuntu, Arial, sans-serif',
          'Ubuntu Mono, Courier New, Courier, monospace',
        ],
      },
    });
  }

  function openSelectImage(e) {
    $('.cke_editor_cl-email-editor_dialog').hide();
    $('.cke_dialog_background_cover').hide();
    const triggleId = $(e.target).attr('data-triggle');

    showDialog(DIALOG_TYPE.SELECT_IMAGE_DIALOG, {
      onImgSelect: (url) => {
        $(`#${triggleId}`)
          .parent()
          .siblings('.cke_dialog_ui_hbox_first')
          .eq(0)
          .find('input')[0].value = url;
      },
      onClose: () => {
        $('.cke_editor_cl-email-editor_dialog').show();
        $('.cke_dialog_background_cover').show();
      },
    });
  }

  useEffect(() => {
    if (rights.checkRight('feature.page_source_forbidden')) {
      // hide source
      const index = toolbarGroups.findIndex((g) => g.name === 'document');
      if (index > -1) {
        toolbarGroups.splice(index, 1);
      }
    }
    initCkeditor(content);

    return () => {
      ckeditor.current?.destroy();
    };
  }, []);

  let html;
  if (content) {
    html = formatLinkHref(content, name, ($dom, ...args) => {
      const href = $dom.attr('href');
      const matches = href?.match(/^\$\{[^!]+!'(.*)'}$/);

      if (matches) {
        const [_, url = href] = matches || [];
        return getURLFromShortLink(url, ...args);
      }
      return href;
    });

    html = filterXss(html);
  }

  return (
    <>
      <div
        contentEditable={true}
        name={EMAIL_EDITOR_ID}
        id={EMAIL_EDITOR_ID}
        dangerouslySetInnerHTML={{ __html: html }}
        style={style}
      />
      <div onClick={openSelectImage} id="image-handler" />
    </>
  );
}
