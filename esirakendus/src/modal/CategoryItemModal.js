import React, {useEffect, useState} from 'react';
import {Button, Modal, Spinner} from 'react-bootstrap';
import CategoryCreationModal from "./CategoryCreationModal";
import {getRequest, getUser} from "../Auth";
import PropTypes from "prop-types";

const CategoryItemModal = ({onCategorySelect}) => {
    const [items, setItems] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [show, setShow] = useState(false);

    useEffect(() => {
        const fetchItems = async () => {
            setLoading(true);
            const user = await getUser();
            try {
                const response = await getRequest(`/api/category/default/${user}`);
                if (response.status === 200) {
                    setItems(response.data.map((item, index) => ({
                        ...item,
                        uniqueKey: item.id || `fallback-${index}`
                    })));
                    setError(null);
                }
            } catch (error) {
                setError('Error fetching items. Please try again later.');
            } finally {
                setLoading(false);
            }
        };

        fetchItems();
        return () => {
            setItems([]);
            setError(null);
        };
    }, [show]);

    const convertToEmoji = (unicode) => {
        return unicode ? String.fromCodePoint(parseInt(unicode, 16)) : "";
    };

    const handleCategoryClick = (category) => {
        onCategorySelect(category);
        handleClose();
    };

    const handleShow = () => setShow(true);
    const handleClose = () => setShow(false);

    return (
        <>
            <Button variant="primary" onClick={handleShow}>Choose Category</Button>
            <Modal show={show} onHide={handleClose} centered>
                <Modal.Header closeButton>
                    <Modal.Title>Choose a Category</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <div style={{marginBottom: 25}}>
                        <CategoryCreationModal onCategoryCreate={handleCategoryClick}/>
                    </div>

                    {loading && (
                        <div className="text-center">
                            <Spinner animation="border"/>
                        </div>
                    )}

                    {error && !loading && (
                        <div className="text-center text-danger">
                            <strong>{error}</strong>
                        </div>
                    )}

                    {!loading && items.length > 0 && (
                        items.map((item) => (
                            <div
                                key={item.uniqueKey}
                                style={{
                                    backgroundColor: item.color || "transparent",
                                    padding: "10px",
                                    margin: "5px 0",
                                    borderRadius: "5px",
                                    display: 'flex',
                                    justifyContent: 'center',
                                    alignItems: 'center',
                                }}
                                onClick={() => handleCategoryClick(item)}
                            >
                                <strong style={{marginRight: '10px'}}>{item.name}</strong>
                                <span>{convertToEmoji(item.emojiUnicodeRepresentation) || ""}</span>
                            </div>
                        ))
                    )}

                    {!loading && items.length === 0 && (
                        <div>No items found</div>
                    )}
                </Modal.Body>
            </Modal>
        </>
    );
};

CategoryItemModal.propTypes = {
    onCategorySelect: PropTypes.func.isRequired,
};

export default CategoryItemModal;