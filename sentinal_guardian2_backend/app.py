from flask import Flask
from config import Config
from extensions import db, jwt, cors
from routes import init_routes
import os

def create_app(config_class=Config):
    app = Flask(__name__)
    app.config.from_object(config_class)

    db.init_app(app)
    jwt.init_app(app)
    cors.init_app(app)

    init_routes(app)

    with app.app_context():
        db.create_all()

    return app

if __name__ == '__main__':
    app = create_app()
    # Run the app on all interfaces to allow the Android emulator to connect (10.0.2.2 usually maps to 127.0.0.1 on the host, but 0.0.0.0 is safer)
    app.run(debug=True, host='0.0.0.0', port=5000)
