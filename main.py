from flask import Flask, jsonify

from adafruit_blinka import board
#import neopixel
import time

app = Flask(__name__)

#pixels = neopixel.NeoPixel(board.D18, 55)

@app.route('/', methods=['GET'])
def getAll():
    return 'Hello, World!'

@app.route('/all/open', methods=['GET'])
def openAll():
	#pixels.fills((255,255,255))
    return 'Hello, World!'

@app.route('/all/close', methods=['GET'])
def closeAll():
    #pixels.fills((0,0,0))
    return 'Hello, World!'
