from flask import Blueprint, request, jsonify
from extensions import db
from models import User, Contact, HistoryLog
from flask_jwt_extended import create_access_token, jwt_required, get_jwt_identity
from datetime import datetime

auth_bp = Blueprint('auth', __name__, url_prefix='/api/auth')
profile_bp = Blueprint('profile', __name__, url_prefix='/api/profile')
contacts_bp = Blueprint('contacts', __name__, url_prefix='/api/contacts')
history_bp = Blueprint('history', __name__, url_prefix='/api/history')
alert_bp = Blueprint('alert', __name__, url_prefix='/api/alert')

@auth_bp.route('/signup', methods=['POST'])
def signup():
    data = request.get_json()
    name = data.get('name')
    email = data.get('email')
    password = data.get('password')
    phone = data.get('phone')

    if not all([name, email, password]):
        return jsonify({"message": "Name, email and password are required"}), 400

    if User.query.filter_by(email=email).first():
        return jsonify({"message": "User already exists"}), 400

    user = User(name=name, email=email, phone=phone)
    user.set_password(password)
    db.session.add(user)
    db.session.commit()

    return jsonify({"message": "User created successfully"}), 201

@auth_bp.route('/login', methods=['POST'])
def login():
    data = request.get_json()
    email = data.get('email')
    password = data.get('password')

    user = User.query.filter_by(email=email).first()
    if not user or not user.check_password(password):
        return jsonify({"message": "Invalid email or password"}), 401

    access_token = create_access_token(identity=str(user.id))
    return jsonify({
        "access_token": access_token,
        "user": {
            "id": user.id,
            "name": user.name,
            "email": user.email,
            "phone": user.phone
        }
    }), 200

@profile_bp.route('', methods=['GET'])
@jwt_required()
def get_profile():
    current_user_id = get_jwt_identity()
    user = User.query.get(current_user_id)
    if not user:
        return jsonify({"message": "User not found"}), 404

    return jsonify({
        "id": user.id,
        "name": user.name,
        "email": user.email,
        "phone": user.phone
    }), 200

@profile_bp.route('/update', methods=['PUT'])
@jwt_required()
def update_profile():
    current_user_id = get_jwt_identity()
    user = User.query.get(current_user_id)
    if not user:
        return jsonify({"message": "User not found"}), 404

    data = request.get_json()
    if 'name' in data:
        user.name = data['name']
    if 'phone' in data:
        user.phone = data['phone']
        
    db.session.commit()
    return jsonify({"message": "Profile updated successfully"}), 200

@contacts_bp.route('', methods=['GET'])
@jwt_required()
def get_contacts():
    current_user_id = get_jwt_identity()
    contacts = Contact.query.filter_by(user_id=current_user_id).all()
    return jsonify([{
        "id": c.id,
        "name": c.name,
        "phone": c.phone,
        "relation": c.relation
    } for c in contacts]), 200

@contacts_bp.route('', methods=['POST'])
@jwt_required()
def add_contact():
    current_user_id = get_jwt_identity()
    data = request.get_json()
    
    if not data.get('name') or not data.get('phone'):
        return jsonify({"message": "Name and phone are required"}), 400

    contact = Contact(
        user_id=current_user_id,
        name=data['name'],
        phone=data['phone'],
        relation=data.get('relation')
    )
    db.session.add(contact)
    db.session.commit()
    return jsonify({"message": "Contact added successfully", "id": contact.id}), 201

@contacts_bp.route('/<int:contact_id>', methods=['DELETE'])
@jwt_required()
def delete_contact(contact_id):
    current_user_id = get_jwt_identity()
    contact = Contact.query.filter_by(id=contact_id, user_id=current_user_id).first()
    if not contact:
        return jsonify({"message": "Contact not found"}), 404

    db.session.delete(contact)
    db.session.commit()
    return jsonify({"message": "Contact deleted successfully"}), 200

@history_bp.route('', methods=['GET'])
@jwt_required()
def get_history():
    current_user_id = get_jwt_identity()
    logs = HistoryLog.query.filter_by(user_id=current_user_id).order_by(HistoryLog.timestamp.desc()).all()
    return jsonify([{
        "id": log.id,
        "event_type": log.event_type,
        "description": log.description,
        "timestamp": log.timestamp.isoformat(),
        "location_lat": log.location_lat,
        "location_lng": log.location_lng
    } for log in logs]), 200

@history_bp.route('', methods=['POST'])
@jwt_required()
def add_history():
    current_user_id = get_jwt_identity()
    data = request.get_json()
    
    if not data.get('event_type'):
        return jsonify({"message": "Event type is required"}), 400

    log = HistoryLog(
        user_id=current_user_id,
        event_type=data['event_type'],
        description=data.get('description'),
        location_lat=data.get('location_lat'),
        location_lng=data.get('location_lng')
    )
    db.session.add(log)
    db.session.commit()
    return jsonify({"message": "Log added successfully", "id": log.id}), 201

@alert_bp.route('/send', methods=['POST'])
@jwt_required()
def send_alert():
    # In a real app, this might trigger push notifications, emails, or integrate with Twilio.
    # Since the Android app handles SMS natively as per requirements, this endpoint
    # will primarily serve to log the alert event centrally.
    current_user_id = get_jwt_identity()
    data = request.get_json()
    
    log = HistoryLog(
        user_id=current_user_id,
        event_type="EMERGENCY_ALERT_TRIGGERED",
        description="Fall detected, alerts sent to contacts.",
        location_lat=data.get('location_lat'),
        location_lng=data.get('location_lng')
    )
    db.session.add(log)
    db.session.commit()
    return jsonify({"message": "Alert logged successfully"}), 200

def init_routes(app):
    app.register_blueprint(auth_bp)
    app.register_blueprint(profile_bp)
    app.register_blueprint(contacts_bp)
    app.register_blueprint(history_bp)
    app.register_blueprint(alert_bp)
