from flask import Flask, jsonify, request

#from adafruit_blinka import board
#import neopixel
import time

app = Flask(__name__)

#pixels = neopixel.NeoPixel(board.D18, 55)

@app.route('/', methods=['GET'])
def getAll():
    return 'Hello Led God'

@app.route('/all/open', methods=['GET'])
def openAll():
	#pixels.fills((255,255,255))
    return 'Hello, World!'

@app.route('/all/close', methods=['GET'])
def closeAll():
    #pixels.fills((0,0,0))
    return 'Hello, World!'

@app.route('/all/color', methods=['GET','POST'])
def colorAll():
    color = request.args['color']
    #pixels.fills((int(color[:2], 16), int(color[2:4], 16), int(color[-2:], 16)))
    return "color changed"


if __name__ == '__main__':
  app.run(host='0.0.0.0', port=80, debug=True)
