import React, {useState} from 'react';
import {Button, Modal} from 'react-bootstrap';
import {SketchPicker} from 'react-color';
import 'bootstrap/dist/css/bootstrap.min.css';
import PropTypes from "prop-types";
import {useTranslation} from 'react-i18next';

const ColorPickerModal = ({onColorSelect}) => {
    const {t, ready} = useTranslation();
    const [showModal, setShowModal] = useState(false);
    const [selectedColor, setSelectedColor] = useState('#FFFFFF');

    const handleClose = () => {
        setShowModal(false);
        onColorSelect(selectedColor);
    };

    const handleShow = () => setShowModal(true);

    const handleChangeComplete = (color) => {
        setSelectedColor(color.hex);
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
                }}>
                {t('colorPickerModal.selectColor')}
            </Button>
            <div
                style={{
                    width: '30px',
                    height: '30px',
                    backgroundColor: selectedColor,
                    border: '1px solid #000',
                    borderRadius: '0.375rem',
                }}
            ></div>

            <Modal show={showModal} onHide={handleClose} centered>
                <Modal.Header closeButton>
                    <Modal.Title>{t('colorPickerModal.selectColor')}</Modal.Title>
                </Modal.Header>

                <Modal.Body
                    className="d-flex justify-content-center align-items-center"
                    style={{
                        padding: '0',
                        display: 'flex',
                        flexDirection: 'column',
                        height: '30vh',
                    }}
                >
                    <SketchPicker
                        color={selectedColor}
                        onChangeComplete={handleChangeComplete}
                        disableAlpha
                        presetColors={[]}
                        showAlpha={false}
                        style={{
                            width: '100%',
                            height: '100%',
                        }}
                    />
                </Modal.Body>

                <Modal.Footer>
                    <Button variant="primary" onClick={handleClose}>
                        {t('colorPickerModal.saveColorButton')}
                    </Button>
                </Modal.Footer>
            </Modal>
        </div>
    );
};

ColorPickerModal.propTypes = {
    onColorSelect: PropTypes.func.isRequired,
};

export default ColorPickerModal;
