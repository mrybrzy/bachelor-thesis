import React, {useState} from 'react';
import {Button, Form, Modal} from 'react-bootstrap';
import EmojiPicker from 'emoji-picker-react';
import PropTypes from "prop-types";
import {useTranslation} from 'react-i18next';

const EmojiPickerModal = ({onEmojiSelect}) => {
    const {t, ready} = useTranslation();
    const [show, setShow] = useState(false);
    const [selectedEmoji, setSelectedEmoji] = useState({
        emoji: '❓',
        unified: '2753'
    });

    const handleShow = () => {
        setShow(true);
    };

    const handleClose = () => {
        onEmojiSelect(selectedEmoji);
        setShow(false);
    };

    const handleEmojiClick = (emojiData) => {
        setSelectedEmoji(emojiData);
    };
    if (!ready) return null;

    return (
        <div style={{display: 'flex', alignItems: 'center', gap: '10px'}}>
            <Button
                variant="primary"
                onClick={handleShow}
                style={{
                    fontSize: '12px',
                    padding: '3px 8px',
                    height: '40px',
                    width: '80px',
                }}
            >
                {t('emojiPickerModal.selectEmojiButton')}
            </Button>

            <div
                style={{
                    fontSize: '30px',
                    width: '30px',
                    height: '30px',
                    display: 'flex',
                    justifyContent: 'center',
                    alignItems: 'center',
                    overflow: 'hidden',
                }}
            >
                <p style={{margin: 0, lineHeight: '1'}}>{selectedEmoji.emoji}</p>
            </div>

            <Modal show={show} onHide={handleClose}>
                <Modal.Header closeButton>
                    <Modal.Title>{t('emojiPickerModal.pickEmojiTitle')}</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <EmojiPicker style={{width: '100%'}} onEmojiClick={handleEmojiClick} disableSearchBar={true} previewConfig={{ showPreview: false }} lazyLoadEmojis={true}/>
                </Modal.Body>
                <Modal.Footer>
                    <Form.Control
                        type="text"
                        value={selectedEmoji.emoji || ''}
                        placeholder={t('emojiPickerModal.selectedEmojiPlaceholder')}
                        readOnly
                        style={{
                            fontSize: '45px',
                            textAlign: 'center',
                            height: '60px',
                            width: '100%',
                            cursor: 'default',
                        }}
                    />
                    <Button variant="primary" onClick={handleClose}>
                        {t('emojiPickerModal.saveEmojiButton')}
                    </Button>
                </Modal.Footer>
            </Modal>
        </div>
    );
};

EmojiPickerModal.propTypes = {
    onEmojiSelect: PropTypes.func.isRequired,
};

export default EmojiPickerModal;
