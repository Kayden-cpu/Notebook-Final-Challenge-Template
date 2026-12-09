import Foundation
import Observation
import FirebaseAuth

struct Note: Identifiable, Decodable, Hashable {
    let id: String
    let title: String
    let content: String
    let color: String
    var pinned: Bool = false

    // Notes saved before pinning existed come back without the field.
    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        id = try c.decode(String.self, forKey: .id)
        title = try c.decode(String.self, forKey: .title)
        content = try c.decodeIfPresent(String.self, forKey: .content) ?? ""
        color = try c.decodeIfPresent(String.self, forKey: .color) ?? "gray"
        pinned = try c.decodeIfPresent(Bool.self, forKey: .pinned) ?? false
    }
    private enum CodingKeys: String, CodingKey { case id, title, content, color, pinned }
}

struct NoteBody: Encodable {
    let title: String
    let content: String
    let color: String
    let pinned: Bool
}

struct PinBody: Encodable { let pinned: Bool }

/// Talks to the NestJS API; every request carries the Firebase ID token.
@Observable
final class NotesViewModel {
    var notes: [Note] = []
    var isLoading = true
    var errorMessage: String?

    private let apiBase = "http://localhost:3000"

    func load() async {
        errorMessage = nil
        do {
            notes = try await send("GET", "/notes")
            isLoading = false
        } catch {
            errorMessage = Self.text(for: error)
            isLoading = false
        }
    }

    /// Creates a note when `id` is nil, otherwise updates it. Throws so the editor can show the error.
    func save(id: String?, title: String, content: String, color: String, pinned: Bool) async throws {
        let body = try JSONEncoder().encode(NoteBody(title: title, content: content, color: color, pinned: pinned))
        let _: Note = try await send(id == nil ? "POST" : "PATCH", id.map { "/notes/\($0)" } ?? "/notes", body: body)
        await load()
    }

    func togglePin(_ note: Note) async {
        do {
            let body = try JSONEncoder().encode(PinBody(pinned: !note.pinned))
            let _: Note = try await send("PATCH", "/notes/\(note.id)", body: body)
            await load()
        } catch {
            errorMessage = Self.text(for: error)
        }
    }

    func delete(id: String) async throws {
        let _: Empty = try await send("DELETE", "/notes/\(id)")
        await load()
    }

    private struct Empty: Decodable {}

    private func send<T: Decodable>(_ method: String, _ path: String, body: Data? = nil) async throws -> T {
        guard let token = try await Auth.auth().currentUser?.getIDToken() else { throw APIError.signedOut }
        var request = URLRequest(url: URL(string: apiBase + path)!)
        request.httpMethod = method
        request.timeoutInterval = 10
        request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        if let body {
            request.setValue("application/json", forHTTPHeaderField: "Content-Type")
            request.httpBody = body
        }
        let (data, response) = try await URLSession.shared.data(for: request)
        let status = (response as? HTTPURLResponse)?.statusCode ?? 0
        guard (200..<300).contains(status) else { throw APIError.status(status) }
        if T.self == Empty.self { return Empty() as! T }
        return try JSONDecoder().decode(T.self, from: data)
    }

    enum APIError: Error { case signedOut, status(Int) }

    static func text(for error: Error) -> String {
        switch error {
        case APIError.signedOut: return "You are signed out."
        case APIError.status(401): return "Your session expired. Please log in again."
        case APIError.status(let code): return "Request failed (\(code))."
        case is URLError: return "Could not reach the server. Is the API running?"
        default: return "Something went wrong. Please try again."
        }
    }
}
