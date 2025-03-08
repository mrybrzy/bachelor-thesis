import React, {useState} from 'react';
import {Button, Modal} from 'react-bootstrap';
import {SketchPicker} from 'react-color';
import 'bootstrap/dist/css/bootstrap.min.css';

const ColorPickerModal = ({onColorSelect}) => {
    const [showModal, setShowModal] = useState(false);
    const [selectedColor, setSelectedColor] = useState('#fff');

    const handleClose = () => {
        setShowModal(false);
        onColorSelect(selectedColor);
        console.log("saved color ", selectedColor);
    };

    const handleShow = () => setShowModal(true);

    const handleChangeComplete = (color) => {
        setSelectedColor(color.hex);
        console.log("chosen color ", color.hex);
    };

    return (
        <div>
            <Button variant="primary" onClick={handleShow}>
                Select Color
            </Button>

            <Modal show={showModal} onHide={handleClose}>
                <Modal.Header closeButton>
                    <Modal.Title>Pick a Color</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <SketchPicker
                        color={selectedColor}
                        onChangeComplete={handleChangeComplete}
                        disableAlpha
                        presetColors={[]}
                        showAlpha={false}
                    />
                </Modal.Body>
                <Modal.Footer>
                    <Button variant="secondary" onClick={handleClose}>
                        Close
                    </Button>
                    <Button variant="primary" onClick={handleClose}>
                        Save Color
                    </Button>
                </Modal.Footer>
            </Modal>

            <div style={{marginTop: 20}}>
                <div
                    style={{
                        width: '100px',
                        height: '100px',
                        backgroundColor: selectedColor,
                        border: '1px solid #000',
                    }}
                ></div>
            </div>
        </div>
    );
};

export default ColorPickerModal;
