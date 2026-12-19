# Usage: blender -b -P render.py -- forte.glb out.png front34|rear34|rear34L|side|hero [samples]
# Bring your own Forte TD model as forte.glb (not included). mods.py adds the owner's body mods.
import bpy, mathutils, math, sys
argv = sys.argv[sys.argv.index("--")+1:]
SRC, OUT, VIEW = argv[0], argv[1], argv[2]   # VIEW: front34 | rear34 | side
SAMPLES = int(argv[3]) if len(argv) > 3 else 64

bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=SRC)
for o in list(bpy.data.objects):
    if (o.type == 'MESH' and not o.data.polygons) or o.type in ('CAMERA', 'LIGHT'):
        bpy.data.objects.remove(o)
meshes = [o for o in bpy.data.objects if o.type == 'MESH']

# SketchUp faces are often inverted and the glTF carries matching custom normals:
# drop those, recalculate outward normals, and shade smooth by angle.
import bmesh
for o in meshes:
    if o.data.has_custom_normals:
        bpy.context.view_layer.objects.active = o
        bpy.ops.mesh.customdata_custom_splitnormals_clear()
# The SketchUp export is hundreds of separate pieces; seams between them stop smoothing and leave
# crumpled triangle patches. Join everything, weld the seams, then smooth by angle.
for o in bpy.data.objects: o.select_set(o in meshes)
bpy.context.view_layer.objects.active = meshes[0]
bpy.ops.object.make_single_user(object=True, obdata=True)
bpy.ops.object.parent_clear(type='CLEAR_KEEP_TRANSFORM')     # bake world placement before joining
bpy.ops.object.transform_apply(location=True, rotation=True, scale=True)
bpy.ops.object.join()
car_obj = bpy.context.view_layer.objects.active
bm = bmesh.new(); bm.from_mesh(car_obj.data)
bmesh.ops.remove_doubles(bm, verts=bm.verts, dist=0.004)
bmesh.ops.recalc_face_normals(bm, faces=bm.faces)
for e in bm.edges:                       # keep material boundaries crisp (glass/paint/trim)
    fs = e.link_faces
    if len(fs) == 2 and fs[0].material_index != fs[1].material_index: e.smooth = False
bm.to_mesh(car_obj.data); bm.free()
bpy.ops.object.select_all(action='DESELECT'); car_obj.select_set(True)
bpy.ops.object.shade_auto_smooth(angle=0.75)
wn = car_obj.modifiers.new('wn', 'WEIGHTED_NORMAL'); wn.keep_sharp = True; wn.weight = 50
meshes = [car_obj]

# Normalise: car centred on origin, sitting on z=0, long axis = Y, length 4.5 m.
lo = mathutils.Vector((1e9,)*3); hi = -lo
for o in meshes:
    for c in o.bound_box:
        w = o.matrix_world @ mathutils.Vector(c)
        lo = mathutils.Vector(map(min, lo, w)); hi = mathutils.Vector(map(max, hi, w))
root = bpy.data.objects.new("car", None); bpy.context.scene.collection.objects.link(root)
for o in bpy.data.objects:
    if o.parent is None and o is not root: o.parent = root
s = 4.5 / (hi.y - lo.y)
root.scale = (s, s, s)
root.location = (-(lo.x+hi.x)/2*s, -(lo.y+hi.y)/2*s, -lo.z*s)
bpy.context.view_layer.update()

# ---- materials ----
def principled(m):
    if not m.node_tree: return None
    return next((n for n in m.node_tree.nodes if n.type == 'BSDF_PRINCIPLED'), None)
PAINT = {"Body_colour", "__Color_A01_1", "body1"}
def setp(b, col=None, rough=None, metal=None, coat=None, alpha=None):
    if col is not None:
        for l in list(b.inputs["Base Color"].links): b.id_data.links.remove(l)
        b.inputs["Base Color"].default_value = (*col, 1)
    if rough is not None: b.inputs["Roughness"].default_value = rough
    if metal is not None: b.inputs["Metallic"].default_value = metal
    if coat is not None: b.inputs["Coat Weight"].default_value = coat; b.inputs["Coat Roughness"].default_value = 0.03
    if alpha is not None: b.inputs["Alpha"].default_value = alpha
for m in bpy.data.materials:
    m.use_backface_culling = False  # SketchUp faces are often inverted
    b = principled(m)
    if not b: continue
    n = m.name
    if n in PAINT:                       setp(b, (0.86, 0.87, 0.88), 0.3, 0, 1.0)        # pearl white + clear coat
    elif n == "__Color_A10_2":           # tinted windows: dark, soft reflections so the studio light does not blow them out
        setp(b, (0.008, 0.01, 0.014), 0.08, 0, 0.0, 0.93); b.inputs["Specular IOR Level"].default_value = 0.25
    elif n == "__Color_A05_20":          setp(b, (0.9, 0.9, 0.9), 0.0, 0, 1.0, 0.15)     # headlight lens
    elif n in ("Color_001",) or n.startswith("rim"): setp(b, (0.07, 0.075, 0.08), 0.28, 1.0)  # gunmetal wheels
    elif n == "Color_A09":               setp(b, (0.018, 0.018, 0.018), 0.85, 0)         # tyres
    elif n in ("__Color_A05_8", "Color_008"): setp(b, (0.012, 0.012, 0.014), 0.2, 0, 1.0) # gloss black trim / diffuser
    elif n in ("Color_A03", "__Color_A05_11", "__Color_A05_2"):   # gloss (piano) black fog surrounds + front lip; low specular so it stays black
        setp(b, (0.004, 0.004, 0.005), 0.08, 0, 0.45); b.inputs["Specular IOR Level"].default_value = 0.1; b.inputs["Coat IOR"].default_value = 1.25
    elif n == "__Color_A05_19":          setp(b, (0.3, 0.31, 0.33), 0.12, 1.0)          # projector reflector: dark chrome
    elif n in ("__Color_A09_4",):        setp(b, (0.01, 0.01, 0.011), 0.35, 0)          # headlight housing: black
    elif n == "Color_A04":               setp(b, (0.6, 0.61, 0.63), 0.1, 1.0)           # headlight trim: chrome
    elif n == "__Color_A05_29":          setp(b, (0.9, 0.9, 0.92), 0.0, 0, 1.0, 0.08)   # inner lens: clear
    elif n == "Color_004":                setp(b, (0.85, 0.86, 0.88), 0.08, 1.0)              # chrome grille surround
    elif n == "__Color_A04_7":           setp(b, (0.8, 0.8, 0.82), 0.12, 1.0)            # exhaust chrome
    else:
        col = b.inputs["Base Color"].default_value
        if col[0] > 0.5 and col[1] < 0.3:                          # red lamp parts -> smoked
            setp(b, (col[0]*0.45, col[1]*0.3, col[2]*0.3), 0.08)
        else:
            b.inputs["Roughness"].default_value = min(b.inputs["Roughness"].default_value, 0.45)

bpy.context.view_layer.update()
exec(open(__file__.replace("render.py", "mods.py")).read())

# ---- scene ----
sc = bpy.context.scene
sc.render.engine = 'CYCLES'
sc.cycles.samples = SAMPLES
sc.cycles.use_denoising = True
try:
    prefs = bpy.context.preferences.addons["cycles"].preferences
    prefs.compute_device_type = 'METAL'; prefs.get_devices()
    for d in prefs.devices: d.use = True
    sc.cycles.device = 'GPU'
except Exception as e: print("GPU fallback", e)
sc.render.resolution_x, sc.render.resolution_y = (1440, 720) if VIEW == 'hero' else (1600, 1000)
sc.render.film_transparent = True
sc.view_settings.view_transform = 'AgX'
sc.view_settings.look = 'AgX - Medium High Contrast'
if VIEW == 'hero': sc.view_settings.exposure = -0.9   # keep the white paint's shape readable on a dark UI

world = bpy.data.worlds.new("w"); sc.world = world
world.use_nodes = True
world.node_tree.nodes["Background"].inputs[0].default_value = (0.02, 0.03, 0.06, 1)
world.node_tree.nodes["Background"].inputs[1].default_value = 0.6

def area(name, loc, size, energy, color=(1, 1, 1)):
    l = bpy.data.lights.new(name, 'AREA'); l.size = size; l.energy = energy; l.color = color
    o = bpy.data.objects.new(name, l); sc.collection.objects.link(o); o.location = loc
    d = mathutils.Vector((0, 0, 0.6)) - mathutils.Vector(loc)
    o.rotation_euler = d.to_track_quat('-Z', 'Y').to_euler()
area("key", (5, -4, 6), 6, 2500)
area("top", (0, 0, 7), 8, 900)
area("rimL", (-6, 3, 2.5), 4, 1100, (0.8, 0.88, 1.0))   # cool blue rim, BYD vibe
area("rimR", (6, 4, 2.5), 4, 800, (0.88, 0.88, 1.0))

# Glossy dark floor that only shows reflections + shadow (shadow catcher keeps background transparent).
bpy.ops.mesh.primitive_plane_add(size=40, location=(0, 0, 0))
floor = bpy.context.active_object
floor.is_shadow_catcher = True

cam_d = bpy.data.cameras.new("cam"); cam_d.lens = 70
cam = bpy.data.objects.new("cam", cam_d); sc.collection.objects.link(cam); sc.camera = cam
pos = {"front34": (5.2, -7.8, 2.3), "rear34": (-5.2, 7.8, 2.4), "rear34L": (5.0, 7.9, 2.0), "side": (9.5, 0, 1.4), "wheel": (2.6, 1.9, 0.6), "front": (0.0, -9.0, 1.0), "top": (0.01, -0.5, 9.0), "hl": (1.9, -4.3, 1.05), "fc": (2.4, -5.6, 1.1), "hero": (5.4, 8.6, 2.1)}[VIEW]
cam.location = pos
target = {'wheel': mathutils.Vector((0.8, 1.31, 0.34)), 'hl': mathutils.Vector((0.45, -2.05, 0.62)), 'fc': mathutils.Vector((0.25, -2.0, 0.55)), 'hero': mathutils.Vector((0.0, 0.25, 0.55))}.get(VIEW, mathutils.Vector((0, 0, 0.62)))
cam.rotation_euler = (target - mathutils.Vector(pos)).to_track_quat('-Z', 'Y').to_euler()

sc.render.filepath = OUT
bpy.ops.render.render(write_still=True)
print("WROTE", OUT)
