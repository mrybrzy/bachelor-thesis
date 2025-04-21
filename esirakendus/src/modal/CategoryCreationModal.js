import React, {useEffect, useState} from "react";
import {Alert, Button, Col, Form, Modal, Row} from "react-bootstrap";
import ColorPickerModal from "./ColorPickerModal";
import EmojiPickerModal from "./EmojiPickerModal";
import PropTypes from 'prop-types';
import {useTranslation} from "react-i18next";
import "bootstrap/dist/css/bootstrap.min.css";
import {displayErrorMessage, getUser, postRequest} from "../authentication/Auth";

const CategoryCreationModal = ({onCategoryCreate, budgetType}) => {
    const {t, ready} = useTranslation();
    const [show, setShow] = useState(false);
    const [name, setName] = useState("");
    const [color, setColor] = useState("#ffffff");
    const [emoji, setEmoji] = useState({
        emoji: "❓",
        unified: "2753",
    });
    const [errorMessage, setErrorMessage] = useState("");

    const handleShow = () => setShow(true);
    const handleClose = () => setShow(false);

    const handleNameChange = (event) => {
        setName(event.target.value);
    };

    const handleColorChange = (selectedColor) => {
        setColor(selectedColor);
    };

    const handleEmojiChange = (selectedEmoji) => {
        setEmoji(selectedEmoji);
    };

    const handleSubmit = async (event) => {
        event.preventDefault();
        const emojiUnicode = emoji?.unified || "";

        const payload = {
            name: name,
            categoryType: budgetType,
            color: color,
            emojiUnicodeRepresentation: emojiUnicode,
            authorEmail: await getUser(),
        };

        const response = await postRequest("/api/category", payload)
        if (response.status === 201) {
            onCategoryCreate(response.data);
            setName("");
            handleClose();
        } else if (response?.error) {
            setErrorMessage(response.error);
            return;
        }
    };

    useEffect(() => {
        const clear = displayErrorMessage(errorMessage, setErrorMessage, true);
        return clear;
    }, [errorMessage]);
    if (!ready) return null;

    return (
        <>
            <Button variant="primary" onClick={handleShow}>{t("categoryCreationModal.createCategoryButton")}</Button>
            <Modal show={show} onHide={handleClose} centered size="sm">
                <Modal.Header closeButton>
                    <Modal.Title>{t("categoryCreationModal.createCategoryTitle")}</Modal.Title>
                </Modal.Header>
                {errorMessage && (
                    <div className="w-100 px-3 pt-3">
                        <Alert variant="danger" className="w-100 mb-0">
                            {errorMessage}
                        </Alert>
                    </div>
                )}
                <Modal.Body>
                    <Form onSubmit={handleSubmit}>
                        <Form.Group controlId="name">
                            <Form.Control
                                type="text"
                                name="name"
                                value={name}
                                onChange={handleNameChange}
                                placeholder={t("categoryCreationModal.enterCategoryName")}
                            />
                        </Form.Group>

                        <Row style={{marginTop: "15px"}} className="d-flex align-items-center">
                            <Col xs={6}>
                                <ColorPickerModal selectedColor={color} onColorSelect={handleColorChange}/>
                            </Col>
                            <Col xs={6}>
                                <EmojiPickerModal selectedEmoji={emoji} onEmojiSelect={handleEmojiChange}/>
                            </Col>
                        </Row>

                        <Button variant="primary" type="submit" onClick={handleSubmit}
                                style={{width: "100%", marginTop: "15px"}}>
                            {t("categoryCreationModal.submitButton")}
                        </Button>
                    </Form>
                </Modal.Body>
            </Modal>
        </>
    );
};

CategoryCreationModal.propTypes = {
    onCategoryCreate: PropTypes.func.isRequired,
};

export default CategoryCreationModal;
