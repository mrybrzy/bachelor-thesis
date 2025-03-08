import React, {useEffect, useState} from "react";
import {Button, Col, Container, Form, Row} from "react-bootstrap";
import axios from "axios";
import ColorPickerModal from './ColorPickerModal';
import EmojiPickerModal from './EmojiPickerModal';
import "bootstrap/dist/css/bootstrap.min.css";
import './FormComponent.css';

const FormComponent = () => {
    const [name, setName] = useState("");
    const [color, setColor] = useState("#ffde34");
    const [emoji, setEmoji] = useState({
        emoji: '😄',
        unified: '1f604'
    });

    const handleNameChange = (event) => {
        setName(event.target.value);
    }

    const handleColorChange = (selectedColor) => {
        setColor(selectedColor);
    };

    const handleEmojiChange = (selectedEmoji) => {
        console.log("Selected Emoji:", selectedEmoji);
        if (selectedEmoji && selectedEmoji.unified) {
            setEmoji(selectedEmoji);
        } else {
            setEmoji(null);
        }
    };

    useEffect(() => {
        console.log("selected color in form", color);
    }, [color]);
    useEffect(() => {
        if (emoji) {
            console.log("emoji was changed to", emoji.unified);
        }
    }, [emoji]);

    const handleSubmit = async (event) => {
        event.preventDefault();

        const token = localStorage.getItem('token');
        console.log('Token:', token);

        const emojiUnicode = emoji?.unified || '';
        console.log('Emoji being sent:', emojiUnicode);

        if (!name || name.trim() === "") {
            alert("Name is required. Please enter a category name.");
            return;
        }

        const payload = {
            "name": name,
            "color": color,
            "emojiUnicodeRepresentation": emojiUnicode,
            "author": localStorage.getItem("username"),
        };
        console.log('Payload being sent:', payload);

        try {
            await axios.post('/api/category', payload, {
                headers: {
                    'Authorization': `Bearer ${token}`,
                }
            });
            console.log("Category created successfully");
            window.location.reload();
        } catch (error) {
            console.error("Error creating category", error);
            alert("Error creating category.");
        }
    };
    return (
        <Container className="d-flex justify-content-center align-items-center mt-5">
            <div className="form-container p-4 shadow rounded" style={{maxWidth: '500px', width: '100%'}}>
                <h1 className="text-center mb-4">Create your own category</h1>
                <Form onSubmit={handleSubmit}>
                    <Row>
                        <Col md={12}>
                            <Form.Group controlId="name">
                                <Form.Control
                                    type="text"
                                    name="name"
                                    value={name}
                                    onChange={handleNameChange}
                                    placeholder="Enter category name"
                                />
                            </Form.Group>

                            <div
                                style={{
                                    display: 'flex',
                                    gap: '10px',
                                    marginTop: '10px',
                                    width: '100%',
                                }}
                            >
                                <div style={{flex: 1}}>
                                    <ColorPickerModal selectedColor={color} onColorSelect={handleColorChange}/>
                                </div>
                                <div style={{flex: 1}}>
                                    <EmojiPickerModal selectedEmoji={emoji} onEmojiSelect={handleEmojiChange}/>
                                </div>
                            </div>
                        </Col>
                        <Col md={12} className="text-center mt-3">
                            <Button variant="primary" type="submit" style={{width: '100%'}}>
                                Submit
                            </Button>
                        </Col>
                    </Row>
                </Form>
            </div>
        </Container>
    );
};

export default FormComponent;
